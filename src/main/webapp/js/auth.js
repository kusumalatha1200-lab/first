/* ==========================================================================
   js/auth.js — login page
   Location: src/main/webapp/js/auth.js
   Validates the form in the browser, then posts it to com.ek.LoginServlet
   at /login. On success the browser moves to dashboard.html.
   ========================================================================== */
(function () {
  "use strict";

  var form = document.getElementById("login-form");
  if (!form) {
    return;
  }

  var emailField = document.getElementById("login-email");
  var passwordField = document.getElementById("login-password");
  var emailError = document.getElementById("login-email-error");
  var passwordError = document.getElementById("login-password-error");
  var alertBox = document.getElementById("login-alert");
  var submit = form.querySelector("button[type=submit]");

  function setError(field, messageEl, message) {
    var wrap = field.closest(".field");
    if (wrap) {
      wrap.classList.toggle("is-invalid", Boolean(message));
    }
    if (messageEl) {
      messageEl.textContent = message || "";
    }
  }

  function showAlert(message, kind) {
    if (!alertBox) {
      return;
    }
    alertBox.textContent = message;
    alertBox.className = "alert is-visible alert--" + (kind || "error");
  }

  form.addEventListener("submit", function (event) {
    event.preventDefault();

    var email = emailField.value.trim();
    var password = passwordField.value;
    var valid = true;

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(email)) {
      setError(emailField, emailError, "Enter a valid email address.");
      valid = false;
    } else {
      setError(emailField, emailError, "");
    }

    if (password.length < 6) {
      setError(passwordField, passwordError, "Password must be at least 6 characters.");
      valid = false;
    } else {
      setError(passwordField, passwordError, "");
    }

    if (!valid) {
      return;
    }

    if (submit) {
      submit.disabled = true;
      submit.textContent = "Signing in …";
    }

    fetch("/login", {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: new URLSearchParams({ email: email, password: password })
    })
      .then(function (response) {
        return response.json().then(function (data) {
          return { ok: response.ok, data: data };
        });
      })
      .then(function (result) {
        if (result.ok && result.data.ok) {
          showAlert("Welcome back, " + result.data.name + "! Redirecting …", "success");
          window.location.href = "dashboard.html";
          return;
        }
        showAlert(result.data.message || "Sign in failed. Please try again.", "error");
      })
      .catch(function () {
        showAlert("Network problem. Please try again.", "error");
      })
      .finally(function () {
        if (submit) {
          submit.disabled = false;
          submit.textContent = "Sign in";
        }
      });
  });
})();
