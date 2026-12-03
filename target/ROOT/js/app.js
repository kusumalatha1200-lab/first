/* ==========================================================================
   Nova — shared client utilities and progressive enhancements
   ========================================================================== */
(function () {
  'use strict';

  var Nova = (window.Nova = window.Nova || {});

  /* ------------------------------- rendering ------------------------------- */

  Nova.icon = function (name, extra) {
    return '<svg class="icon' + (extra ? ' ' + extra : '') + '" aria-hidden="true" focusable="false">' +
      '<use href="assets/icons.svg#i-' + name + '"></use></svg>';
  };

  Nova.escape = function (value) {
    return String(value == null ? '' : value).replace(/[&<>"']/g, function (character) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[character];
    });
  };

  /* ---------------------------------- api ---------------------------------- */

  Nova.api = function (path, options) {
    var config = options || {};
    var init = {
      method: config.method || 'GET',
      credentials: 'same-origin',
      headers: { Accept: 'application/json' }
    };
    if (config.body) {
      init.headers['Content-Type'] = 'application/x-www-form-urlencoded;charset=UTF-8';
      init.body = new URLSearchParams(config.body).toString();
    }
    return fetch(path, init).then(function (response) {
      return response.json().catch(function () { return {}; }).then(function (data) {
        return { ok: response.ok && data.ok !== false, status: response.status, data: data };
      });
    }).catch(function () {
      return {
        ok: false,
        status: 0,
        data: { message: 'We could not reach the server. Check your connection and try again.' }
      };
    });
  };

  /* --------------------------------- toasts -------------------------------- */

  var toastTimer = null;

  Nova.toast = function (message, tone) {
    var region = document.getElementById('toast-region');
    if (!region) return;
    region.textContent = '';
    var toast = document.createElement('div');
    toast.className = 'toast' + (tone === 'error' ? ' toast--error' : '');
    toast.innerHTML = Nova.icon(tone === 'error' ? 'info' : 'check');
    var label = document.createElement('span');
    label.textContent = message;
    toast.appendChild(label);
    region.appendChild(toast);
    requestAnimationFrame(function () { toast.classList.add('is-visible'); });
    clearTimeout(toastTimer);
    toastTimer = setTimeout(function () {
      toast.classList.remove('is-visible');
      setTimeout(function () { toast.remove(); }, 280);
    }, 3800);
  };

  /* ------------------------------ form helpers ----------------------------- */

  Nova.clearErrors = function (form) {
    form.querySelectorAll('[data-error-for]').forEach(function (slot) {
      slot.textContent = '';
      slot.hidden = true;
    });
    form.querySelectorAll('.is-invalid').forEach(function (input) {
      input.classList.remove('is-invalid');
      input.removeAttribute('aria-invalid');
    });
    var alert = form.querySelector('[data-form-alert]');
    if (alert) {
      alert.hidden = true;
      alert.textContent = '';
    }
  };

  Nova.showAlert = function (form, message) {
    var alert = form.querySelector('[data-form-alert]');
    if (!alert) return;
    alert.textContent = message;
    alert.hidden = false;
  };

  Nova.showErrors = function (form, errors, fallback) {
    var fields = Object.keys(errors || {});
    var firstInput = null;

    fields.forEach(function (field) {
      var slot = form.querySelector('[data-error-for="' + field + '"]');
      if (slot) {
        slot.textContent = errors[field];
        slot.hidden = false;
      }
      var input = form.elements[field];
      if (input && input.classList) {
        input.classList.add('is-invalid');
        input.setAttribute('aria-invalid', 'true');
        if (!firstInput) firstInput = input;
      }
    });

    if (!fields.length && fallback) {
      Nova.showAlert(form, fallback);
    }
    if (firstInput) firstInput.focus();
  };

  Nova.setBusy = function (button, busy, label) {
    if (!button) return;
    if (busy) {
      if (!button.dataset.idleLabel) button.dataset.idleLabel = button.innerHTML;
      button.classList.add('is-loading');
      button.disabled = true;
      button.innerHTML = '<span class="btn__spinner" aria-hidden="true"></span>' +
        '<span>' + (label || 'Please wait…') + '</span>';
    } else {
      button.classList.remove('is-loading');
      button.disabled = false;
      if (button.dataset.idleLabel) button.innerHTML = button.dataset.idleLabel;
    }
  };

  /* --------------------------- password visibility ------------------------- */

  Nova.bindPasswordToggles = function (root) {
    (root || document).querySelectorAll('[data-toggle-password]').forEach(function (button) {
      if (button.dataset.bound) return;
      button.dataset.bound = 'true';
      button.addEventListener('click', function () {
        var input = document.getElementById(button.getAttribute('data-toggle-password'));
        if (!input) return;
        var reveal = input.type === 'password';
        input.type = reveal ? 'text' : 'password';
        button.setAttribute('aria-pressed', String(reveal));
        button.setAttribute('aria-label', reveal ? 'Hide password' : 'Show password');
        var use = button.querySelector('use');
        if (use) use.setAttribute('href', 'assets/icons.svg#i-' + (reveal ? 'eye-off' : 'eye'));
      });
    });
  };

  /* ------------------------------ enhancements ----------------------------- */

  function initHeader() {
    var header = document.querySelector('[data-header]');
    if (!header) return;
    var update = function () {
      header.classList.toggle('is-scrolled', window.scrollY > 10);
    };
    update();
    window.addEventListener('scroll', update, { passive: true });
  }

  function initNavigation() {
    var toggle = document.querySelector('[data-nav-toggle]');
    var nav = document.getElementById('site-nav');
    if (!toggle || !nav) return;

    var close = function () {
      nav.classList.remove('is-open');
      toggle.setAttribute('aria-expanded', 'false');
      document.body.classList.remove('nav-open');
    };

    toggle.addEventListener('click', function () {
      var open = nav.classList.toggle('is-open');
      toggle.setAttribute('aria-expanded', String(open));
      document.body.classList.toggle('nav-open', open);
    });

    nav.querySelectorAll('a').forEach(function (link) {
      link.addEventListener('click', close);
    });

    document.addEventListener('keydown', function (event) {
      if (event.key === 'Escape') close();
    });

    window.addEventListener('resize', function () {
      if (window.innerWidth > 880) close();
    });
  }

  function initReveal() {
    var items = document.querySelectorAll('[data-reveal]');
    if (!items.length) return;
    var reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    if (reduced || !('IntersectionObserver' in window)) {
      items.forEach(function (item) { item.classList.add('is-visible'); });
      return;
    }

    var observer = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (entry.isIntersecting) {
          entry.target.classList.add('is-visible');
          observer.unobserve(entry.target);
        }
      });
    }, { rootMargin: '0px 0px -6% 0px', threshold: 0.1 });

    items.forEach(function (item) { observer.observe(item); });
  }

  function initCounters() {
    document.querySelectorAll('[data-count]').forEach(function (node) {
      var target = Number(node.getAttribute('data-count'));
      if (!isFinite(target)) return;
      var suffix = node.getAttribute('data-suffix') || '';
      if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
        node.textContent = target + suffix;
        return;
      }
      var started = false;
      var observer = new IntersectionObserver(function (entries) {
        entries.forEach(function (entry) {
          if (!entry.isIntersecting || started) return;
          started = true;
          observer.unobserve(node);
          var start = performance.now();
          var tick = function (now) {
            var progress = Math.min((now - start) / 1200, 1);
            var eased = 1 - Math.pow(1 - progress, 3);
            node.textContent = Math.round(target * eased) + suffix;
            if (progress < 1) requestAnimationFrame(tick);
          };
          requestAnimationFrame(tick);
        });
      }, { threshold: 0.4 });
      observer.observe(node);
    });
  }

  function initYear() {
    document.querySelectorAll('[data-year]').forEach(function (node) {
      node.textContent = new Date().getFullYear();
    });
  }

  function init() {
    initHeader();
    initNavigation();
    initReveal();
    initCounters();
    initYear();
    Nova.bindPasswordToggles(document);
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
})();
