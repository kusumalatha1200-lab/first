/* ==========================================================================
   js/main.js — behaviour shared by every page
   Location: src/main/webapp/js/main.js
   Sections:
     1. Sticky header shadow
     2. Mobile navigation toggle
     3. Scroll reveal animation
     4. Footer year
     5. Home page: call the Java Servlet (/hello)
     6. Signed-in state in the navigation
   Plain JavaScript, no framework and no build step.
   ========================================================================== */
(function () {
  "use strict";

  /* ---------- 1. Sticky header shadow ---------- */
  var header = document.querySelector(".header");
  if (header) {
    var onScroll = function () {
      header.classList.toggle("is-scrolled", window.scrollY > 8);
    };
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
  }

  /* ---------- 2. Mobile navigation toggle ---------- */
  var toggle = document.querySelector("[data-nav-toggle]");
  var links = document.getElementById("nav-links");

  if (toggle && links) {
    var closeNav = function () {
      links.classList.remove("is-open");
      toggle.setAttribute("aria-expanded", "false");
    };

    toggle.addEventListener("click", function () {
      var open = links.classList.toggle("is-open");
      toggle.setAttribute("aria-expanded", open ? "true" : "false");
    });

    links.addEventListener("click", function (event) {
      if (event.target.closest("a")) {
        closeNav();
      }
    });

    document.addEventListener("keydown", function (event) {
      if (event.key === "Escape") {
        closeNav();
      }
    });
  }

  /* ---------- 3. Scroll reveal animation ---------- */
  var reveals = document.querySelectorAll(".reveal");

  if (reveals.length) {
    if (!("IntersectionObserver" in window)) {
      reveals.forEach(function (el) { el.classList.add("is-visible"); });
    } else {
      var observer = new IntersectionObserver(
        function (entries) {
          entries.forEach(function (entry) {
            if (entry.isIntersecting) {
              entry.target.classList.add("is-visible");
              observer.unobserve(entry.target);
            }
          });
        },
        { threshold: 0.15, rootMargin: "0px 0px -40px 0px" }
      );
      reveals.forEach(function (el) { observer.observe(el); });
    }
  }

  /* ---------- 4. Footer year ---------- */
  document.querySelectorAll("[data-year]").forEach(function (el) {
    el.textContent = String(new Date().getFullYear());
  });

  /* ---------- 5. Home page: call the Java Servlet ---------- */
  var helloForm = document.getElementById("hello-form");
  var helloOutput = document.getElementById("hello-output");
  var helloTime = document.getElementById("hello-time");
  var helloStatus = document.getElementById("hello-status");

  function sayHello(name) {
    if (!helloOutput) {
      return;
    }

    var url = "/hello" + (name ? "?name=" + encodeURIComponent(name) : "");
    helloOutput.textContent = "Calling /hello …";

    fetch(url, { headers: { Accept: "application/json" } })
      .then(function (response) {
        if (!response.ok) {
          throw new Error("Server returned " + response.status);
        }
        return response.json();
      })
      .then(function (data) {
        helloOutput.textContent = data.message;
        if (helloTime) {
          helloTime.textContent = "Reply received at " + data.serverTime + " from com.ek.HelloServlet";
        }
        if (helloStatus) {
          helloStatus.textContent = "Servlet connected";
        }
      })
      .catch(function () {
        helloOutput.textContent =
          "The servlet could not be reached. Make sure the app is running on Tomcat.";
        if (helloStatus) {
          helloStatus.textContent = "Servlet offline";
        }
      });
  }

  if (helloForm && helloOutput) {
    helloForm.addEventListener("submit", function (event) {
      event.preventDefault();
      var input = document.getElementById("hello-name");
      sayHello(input ? input.value.trim() : "");
    });

    // Greet on first load so visitors immediately see the Java reply.
    sayHello("");
  }

  /* ---------- 6. Signed-in state in the navigation ---------- */
  var sessionSlot = document.querySelector("[data-session-slot]");

  if (sessionSlot) {
    fetch("/session", { headers: { Accept: "application/json" } })
      .then(function (response) { return response.json(); })
      .then(function (data) {
        if (data && data.authenticated) {
          sessionSlot.innerHTML =
            '<a class="nav__link" href="dashboard.html">Dashboard</a>' +
            '<span class="badge">' + data.name + "</span>";
        }
      })
      .catch(function () {
        // Not signed in or endpoint unavailable: keep the default links.
      });
  }
})();
