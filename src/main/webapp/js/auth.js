/* ==========================================================================
   Auth controller — client validation plus servlet-backed login/registration
   ========================================================================== */
(function () {
  'use strict';

  var EMAIL = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;

  var form = document.querySelector('[data-auth-form]');
  if (!form) return;

  var mode = form.getAttribute('data-auth-form');
  var submit = form.querySelector('button[type="submit"]');

  /* Already signed in? Skip the form. */
  Nova.api('/api/session').then(function (result) {
    if (result.ok && result.data && result.data.authenticated) {
      window.location.replace('/dashboard.html');
    }
  });

  form.querySelectorAll('input').forEach(function (input) {
    input.addEventListener('input', function () {
      input.classList.remove('is-invalid');
      input.removeAttribute('aria-invalid');
      var slot = form.querySelector('[data-error-for="' + input.name + '"]');
      if (slot) {
        slot.hidden = true;
        slot.textContent = '';
      }
      var alert = form.querySelector('[data-form-alert]');
      if (alert) alert.hidden = true;
    });
  });

  function validate(values) {
    var errors = {};

    if (mode === 'register' && values.name.trim().length < 2) {
      errors.name = 'Please tell us your full name.';
    }
    if (!EMAIL.test(values.email.trim())) {
      errors.email = 'Enter a valid email address, like you@company.com.';
    }
    if (!values.password) {
      errors.password = 'Please enter your password.';
    } else if (mode === 'register' && (values.password.length < 8 ||
        !/[A-Za-z]/.test(values.password) || !/[0-9]/.test(values.password))) {
      errors.password = 'Use at least 8 characters with a letter and a number.';
    }
    if (mode === 'register' && values.confirm !== values.password) {
      errors.confirm = 'Both passwords need to match.';
    }

    return errors;
  }

  form.addEventListener('submit', function (event) {
    event.preventDefault();
    Nova.clearErrors(form);

    var values = {
      name: form.elements.name ? form.elements.name.value : '',
      email: form.elements.email.value,
      password: form.elements.password.value,
      confirm: form.elements.confirm ? form.elements.confirm.value : ''
    };

    var errors = validate(values);
    if (Object.keys(errors).length) {
      Nova.showErrors(form, errors);
      return;
    }

    var endpoint = mode === 'register' ? '/api/register' : '/api/login';
    var payload = { email: values.email.trim(), password: values.password };
    if (mode === 'register') payload.name = values.name.trim();

    Nova.setBusy(submit, true, mode === 'register' ? 'Creating account…' : 'Signing in…');

    Nova.api(endpoint, { method: 'POST', body: payload }).then(function (result) {
      Nova.setBusy(submit, false);

      if (result.ok) {
        Nova.toast(result.data.message || 'You are signed in.');
        setTimeout(function () {
          window.location.assign(result.data.redirect || '/dashboard.html');
        }, 520);
        return;
      }

      if (result.status === 0) {
        Nova.showAlert(form, result.data.message);
        return;
      }

      if (result.data.errors) {
        Nova.showErrors(form, result.data.errors, result.data.message);
      } else {
        Nova.showAlert(form, result.data.message || 'Something went wrong. Please try again.');
      }
    });
  });
})();
