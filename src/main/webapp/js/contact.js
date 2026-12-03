/* ==========================================================================
   js/contact.js — contact page
   Location: src/main/webapp/js/contact.js
   Validates the form, posts it to com.ek.ContactServlet (/contact) and shows
   the reference number the servlet returns.
   ========================================================================== */
(function () {
  "use strict";

  var form = document.getElementById("contact-form");
  if (!form) {
    return;
  }

  var nameField = document.getElementById("contact-name");
  var emailField = document.getElementById("contact-email");
  var messageField = document.getElementById("contact-message");
  var alertBox = document.getElementById("contact-alert");
  var submit = form.querySelector("button[type=submit]");

  var rules = [
    { field: nameField, error: "contact-name-error", test: function (v) { return v.length >= 2; }, message: "Please enter your name." },
    { field: emailField, error: "contact-email-error", test: function (v) { return /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(v); }, message: "Enter a valid email address." },
    { field: messageField, error: "contact-message-error", test: function (v) { return v.length >= 10; }, message: "Please write at least 10 characters." }
  ];

  function showAlert(message, kind) {
    if (!alertBox) {
      return;
    }
    alertBox.textContent = message;
    alertBox.className = "alert is-visible alert--" + (kind || "error");
  }

  form.addEventListener("submit", function (event) {
    event.preventDefault();

    var values = {
      name: nameField.value.trim(),
      email: emailField.value.trim(),
      message: messageField.value.trim()
    };

    var valid = true;

    rules.forEach(function (rule) {
      var wrap = rule.field.closest(".field");
      var errorEl = document.getElementById(rule.error);
      var ok = rule.test(values[rule.field === nameField ? "name" : rule.field === emailField ? "email" : "message"]);

      if (wrap) {
        wrap.classList.toggle("is-invalid", !ok);
      }
      if (errorEl) {
        errorEl.textContent = ok ? "" : rule.message;
      }
      if (!ok) {
        valid = false;
      }
    });

    if (!valid) {
      return;
    }

    if (submit) {
      submit.disabled = true;
      submit.textContent = "Sending …";
    }

    fetch("/contact", {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: new URLSearchParams(values)
    })
      .then(function (response) {
        return response.json().then(function (data) {
          return { ok: response.ok, data: data };
        });
      })
      .then(function (result) {
        if (result.ok && result.data.ok) {
          showAlert(result.data.message + " Reference " + result.data.reference + ".", "success");
          form.reset();
        } else {
          showAlert(result.data.message || "Your message could not be sent.", "error");
        }
      })
      .catch(function () {
        showAlert("Network problem. Please try again.", "error");
      })
      .finally(function () {
        if (submit) {
          submit.disabled = false;
          submit.textContent = "Send message";
        }
      });
  });
})();
