/* ==========================================================================
   js/dashboard.js — dashboard page
   Location: src/main/webapp/js/dashboard.js
   Reads the signed-in user from com.ek.SessionServlet (/session), redirects
   guests to the login page, shows the message count from /contact and handles
   sign out through com.ek.LogoutServlet (/logout).
   ========================================================================== */
(function () {
  "use strict";

  var page = document.getElementById("dashboard");
  if (!page) {
    return;
  }

  var nameSlots = document.querySelectorAll("[data-user-name]");
  var emailSlots = document.querySelectorAll("[data-user-email]");
  var messageCount = document.getElementById("stat-messages");
  var toast = document.getElementById("toast");

  function showToast(message) {
    if (!toast) {
      return;
    }
    toast.textContent = message;
    toast.classList.add("is-visible");
    window.clearTimeout(showToast.timer);
    showToast.timer = window.setTimeout(function () {
      toast.classList.remove("is-visible");
    }, 2600);
  }

  /* ---------- 1. Who is signed in? ---------- */
  fetch("/session", { headers: { Accept: "application/json" } })
    .then(function (response) { return response.json(); })
    .then(function (data) {
      if (!data || !data.authenticated) {
        window.location.replace("login.html");
        return;
      }

      nameSlots.forEach(function (el) { el.textContent = data.name; });
      emailSlots.forEach(function (el) { el.textContent = data.email; });

      var initials = data.name
        .split(" ")
        .map(function (part) { return part.charAt(0); })
        .join("")
        .slice(0, 2)
        .toUpperCase();

      document.querySelectorAll("[data-user-initials]").forEach(function (el) {
        el.textContent = initials;
      });
    })
    .catch(function () {
      window.location.replace("login.html");
    });

  /* ---------- 2. Live number from ContactServlet ---------- */
  if (messageCount) {
    fetch("/contact", { headers: { Accept: "application/json" } })
      .then(function (response) { return response.json(); })
      .then(function (data) {
        if (data && typeof data.count === "number") {
          messageCount.textContent = String(data.count);
        }
      })
      .catch(function () {
        messageCount.textContent = "–";
      });
  }

  /* ---------- 3. Quick actions ---------- */
  document.querySelectorAll("[data-action]").forEach(function (button) {
    button.addEventListener("click", function () {
      showToast(button.getAttribute("data-action") + " — demo action completed.");
    });
  });

  /* ---------- 4. Sign out ---------- */
  var signOut = document.getElementById("sign-out");
  if (signOut) {
    signOut.addEventListener("click", function () {
      signOut.disabled = true;
      fetch("/logout", { method: "POST" })
        .then(function () {
          window.location.href = "index.html";
        })
        .catch(function () {
          signOut.disabled = false;
          showToast("Could not sign out. Please try again.");
        });
    });
  }
})();
