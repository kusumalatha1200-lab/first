/* ==========================================================================
   Contact controller — client validation plus servlet-backed message delivery
   ========================================================================== */
(function () {
  'use strict';

  var form = document.querySelector('[data-contact-form]');
  if (!form) return;

  var submit = form.querySelector('[data-submit]');
  var success = document.getElementById('contact-success');
  var successText = document.getElementById('contact-success-text');
  var EMAIL = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;

  form.querySelectorAll('input, textarea').forEach(function (input) {
    input.addEventListener('input', function () {
      input.classList.remove('is-invalid');
      input.removeAttribute('aria-invalid');
      var slot = form.querySelector('[data-error-for="' + input.name + '"]');
      if (slot) {
        slot.hidden = true;
        slot.textContent = '';
      }
    });
  });

  function validate(values) {
    var errors = {};

    if (values.name.trim().length < 2) {
      errors.name = 'Please enter your name (2 characters or more).';
    }
    if (!EMAIL.test(values.email.trim())) {
      errors.email = 'Enter a valid email address, like you@company.com.';
    }
    if (!values.subject.trim()) {
      errors.subject = 'Please add a short subject.';
    }
    if (values.message.trim().length < 10) {
      errors.message = 'Please add a little more detail (10 characters or more).';
    }

    return errors;
  }

  form.addEventListener('submit', function (event) {
    event.preventDefault();
    Nova.clearErrors(form);
    if (success) success.hidden = true;

    var values = {
      name: form.elements.name.value,
      email: form.elements.email.value,
      subject: form.elements.subject.value,
      message: form.elements.message.value
    };

    var errors = validate(values);
    if (Object.keys(errors).length) {
      Nova.showErrors(form, errors);
      return;
    }

    Nova.setBusy(submit, true, 'Sending…');

    Nova.api('/api/contact', {
      method: 'POST',
      body: {
        name: values.name.trim(),
        email: values.email.trim(),
        subject: values.subject.trim(),
        message: values.message.trim()
      }
    }).then(function (result) {
      Nova.setBusy(submit, false);

      if (!result.ok) {
        if (result.data.errors) {
          Nova.showErrors(form, result.data.errors, result.data.message);
        } else {
          Nova.toast(result.data.message || 'Your message could not be sent.', 'error');
        }
        return;
      }

      if (success && successText) {
        successText.textContent = result.data.message +
          ' Your reference is ' + result.data.reference + '.';
        success.hidden = false;
        success.scrollIntoView({ block: 'nearest', behavior: 'smooth' });
      }
      form.reset();
      Nova.toast('Message sent — thank you!');
    });
  });
})();
