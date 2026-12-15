(() => {
    "use strict";
    if (window.__testWheelRecorderInstalled || window !== window.top) return;
    window.__testWheelRecorderInstalled = true;

    function send(payload) {
        if (typeof window.__twRecord !== "function") return;
        if (typeof payload.value === "string" && payload.value.length > 16384) return;
        Promise.resolve(window.__twRecord(payload)).catch(() => {});
    }
    function cssString(value) {

        return String(value)
            .replaceAll(
                "\\",
                "\\\\"
            )
            .replaceAll(
                "\"",
                "\\\""
            );
    }

	function isUniqueCssForElement(
	    selector,
	    expectedElement
	) {

	    try {

	        const matches =
	            document.querySelectorAll(
	                selector
	            );

	        return (
	            matches.length === 1
	            && matches[0]
	                === expectedElement
	        );

	    } catch (error) {

	        return false;
	    }
	}


    function locator(element) {
        if (!(element instanceof Element) || element.getRootNode() !== document) return null;
        if (!strictPrivacy && /^[a-zA-Z_][a-zA-Z0-9_-]*$/.test(element.id) && !sensitive(element)) {
            const id = "#" + CSS.escape(element.id);
            if (isUniqueCssForElement(id, element)) return id;
        }
        const name = element.getAttribute("name");
        if (!strictPrivacy && name && /^[a-zA-Z0-9_.:-]+$/.test(name) && !sensitive(element)) {
            const selector = element.tagName.toLowerCase() + '[name="' + cssString(name) + '"]';
            if (isUniqueCssForElement(selector, element)) return selector;
        }
        // Basic positional fallback; review before playback.
        const parts = [];
        for (let node = element; node && node.nodeType === 1; node = node.parentElement) {
            if (parts.length > 40 || (strictPrivacy && !/^(html|body|main|section|article|header|footer|nav|aside|div|span|p|form|fieldset|legend|label|input|button|a|textarea|select|option|ul|ol|li|table|thead|tbody|tfoot|tr|td|th|h[1-6]|details|summary|dialog|figure|figcaption|address|small|strong|em|b|i|svg|g|path)$/.test(node.localName))) return null;
            let index = 1;
            for (let sibling = node.previousElementSibling; sibling; sibling = sibling.previousElementSibling)
                if (sibling.localName === node.localName) index++;
            parts.unshift(CSS.escape(node.localName) + ':nth-of-type(' + index + ')');
        }
        const selector = parts.join(' > ');
        return isUniqueCssForElement(selector, element) ? selector : null;
    }
    function sensitive(element) {
        const hints = [element.type, element.id, element.name, element.autocomplete, element.getAttribute('aria-label'), element.placeholder].join(' ');
        return /password|passwd|passcode|secret|token|api.?key|otp|one-time-code|cc-|cvv|cvc|credit.?card|ssn|pin/i.test(hints);
    }
    function emit(eventType, element, extra = {}) {
        const selector = locator(element);
        if (selector && selector.length <= 2048) send({ eventType, locator: selector, ...extra });
    }
    function resolveInteractableElement(target) {
        if (!(target instanceof Element)) return null;
        return target.closest("button,a,input,textarea,select,[role='button'],[role='link'],[role='tab']");
    }
    function textField(e) {
        return e instanceof HTMLTextAreaElement || (e instanceof HTMLInputElement &&
            /^(text|search|email|tel|url|password|number|date|time|datetime-local|month|week)$/.test(e.type));
    }
    const originalValues = new WeakMap();
    const lastRecordedValues = new WeakMap();
    function recordInputValue(element) {
        if (!textField(element)) return;
        const redact = !captureText || strictPrivacy || sensitive(element);
        // Do not retain raw sensitive text even in the deduplication cache.
        const currentValue = redact ? null : element.value;
        if (currentValue !== null && currentValue.length > 16384) return;
        if (!redact && lastRecordedValues.has(element) && lastRecordedValues.get(element) === currentValue) return;
        if (redact && originalValues.get(element) === true) return;
        if (redact) originalValues.set(element, true);
        else lastRecordedValues.set(element, currentValue);
        emit('INPUT', element, {value: currentValue, sensitive: redact});
    }
    document.addEventListener('focusin', e => { if (e.target instanceof Element) originalValues.delete(e.target); }, true);
    document.addEventListener('input', e => { if (e.isTrusted) recordInputValue(e.target); }, true);
    document.addEventListener('change', e => {
        if (!e.isTrusted) return;
        const el = e.target;
        if (el instanceof HTMLSelectElement) {
            if (el.multiple) return;
            const redact = !captureText || strictPrivacy || sensitive(el);
            emit('SELECT', el, {value: redact ? null : el.value, sensitive: redact});
        } else if (el instanceof HTMLInputElement && el.type === 'checkbox') emit(el.checked ? 'CHECK' : 'UNCHECK', el);
        else if (el instanceof HTMLInputElement && el.type === 'radio' && el.checked) emit('RADIO', el);
        else if (textField(el) && captureText && !sensitive(el)) recordInputValue(el);
    }, true);
    function clickable(e) {
        const el = resolveInteractableElement(e.target);
        return el && !textField(el) && !el.matches('select,input[type=checkbox],input[type=radio],input[type=file],input[type=hidden]') ? el : null;
    }
    // Send click immediately: delayed clicks can disappear when a link navigates.
    document.addEventListener('click', e => { if (e.isTrusted) { const el = clickable(e); if (el) emit('CLICK', el); } }, true);
    document.addEventListener('dblclick', e => { if (e.isTrusted) { const el = clickable(e); if (el) emit('DOUBLE_CLICK', el); } }, true);
    document.addEventListener('keydown', e => {
        if (!e.isTrusted || e.repeat || e.ctrlKey || e.metaKey || e.altKey || e.shiftKey) return;
        if (!['Enter','Tab','Escape','ArrowUp','ArrowDown','ArrowLeft','ArrowRight'].includes(e.key)) return;
        const el = resolveInteractableElement(e.target);
        if (!el || (textField(el) && e.key.startsWith('Arrow')) || (el instanceof HTMLSelectElement && e.key.startsWith('Arrow'))) return;
        emit('PRESS_KEY', el, {value: e.key});
    }, true);
})();
