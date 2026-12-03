/* ==========================================================================
   Dashboard controller — session-guarded data, quick actions and activity
   ========================================================================== */
(function () {
  'use strict';

  var els = {
    firstName: document.querySelector('[data-first-name]'),
    today: document.querySelector('[data-today]'),
    summary: document.querySelector('[data-summary]'),
    userName: document.querySelectorAll('[data-user-name]'),
    userEmail: document.querySelector('[data-user-email]'),
    avatars: document.querySelectorAll('[data-avatar]'),
    stats: document.querySelector('[data-stats]'),
    quick: document.querySelector('[data-quick-actions]'),
    activity: document.querySelector('[data-activity]'),
    activityCount: document.querySelector('[data-activity-count]'),
    activityEmpty: document.querySelector('[data-activity-empty]'),
    progress: document.querySelector('[data-progress]'),
    search: document.querySelector('[data-search]'),
    refresh: document.querySelector('[data-refresh]'),
    signout: document.querySelector('[data-signout]'),
    settings: document.querySelector('[data-settings-link]'),
    notify: document.querySelector('[data-notify]'),
    download: document.querySelector('[data-download]'),
    sidebar: document.getElementById('sidebar'),
    sidebarToggle: document.querySelector('[data-sidebar-toggle]'),
    scrim: document.querySelector('[data-sidebar-scrim]')
  };

  var activityCache = [];

  /* ------------------------------- rendering ------------------------------- */

  function renderUser(user) {
    if (!user) return;
    els.firstName.textContent = user.firstName || 'friend';
    els.userName.forEach(function (node) { node.textContent = user.name; });
    els.avatars.forEach(function (node) { node.textContent = user.initials; });
    if (els.userEmail) els.userEmail.textContent = user.email;
  }

  function renderStats(stats) {
    if (!els.stats || !Array.isArray(stats)) return;
    els.stats.innerHTML = stats.map(function (stat) {
      var up = stat.trend === 'up';
      return '' +
        '<article class="stat-card">' +
          '<div class="stat-card__head">' +
            '<span class="stat-card__icon">' + Nova.icon(stat.icon) + '</span>' +
            '<span class="chip ' + (up ? 'chip--up' : 'chip--down') + '">' +
              Nova.escape(stat.delta) +
            '</span>' +
          '</div>' +
          '<span class="stat-card__label">' + Nova.escape(stat.label) + '</span>' +
          '<span class="stat-card__value">' + Nova.escape(stat.value) + '</span>' +
          '<span class="stat-card__hint">' + Nova.escape(stat.hint) + '</span>' +
        '</article>';
    }).join('');
  }

  function renderProgress(items) {
    if (!els.progress || !Array.isArray(items)) return;
    els.progress.innerHTML = items.map(function (item) {
      var value = Math.max(0, Math.min(100, Number(item.value) || 0));
      return '' +
        '<div class="progress">' +
          '<div class="progress__head">' +
            '<span>' + Nova.escape(item.label) + '</span>' +
            '<span>' + value + '%</span>' +
          '</div>' +
          '<div class="progress__track" role="progressbar" aria-valuenow="' + value + '"' +
            ' aria-valuemin="0" aria-valuemax="100" aria-label="' + Nova.escape(item.label) + '">' +
            '<span class="progress__fill" data-fill="' + value + '" style="width:0%"></span>' +
          '</div>' +
        '</div>';
    }).join('');

    requestAnimationFrame(function () {
      els.progress.querySelectorAll('[data-fill]').forEach(function (fill) {
        fill.style.width = fill.getAttribute('data-fill') + '%';
      });
    });
  }

  function activityMarkup(items) {
    return items.map(function (item) {
      return '' +
        '<li class="activity__item">' +
          '<span class="activity__icon">' + Nova.icon(item.icon) + '</span>' +
          '<span class="activity__body">' +
            '<span class="activity__title">' + Nova.escape(item.title) + '</span>' +
            '<span class="activity__detail">' + Nova.escape(item.detail) + '</span>' +
          '</span>' +
          '<span class="activity__time">' + Nova.escape(item.timeAgo) + '</span>' +
        '</li>';
    }).join('');
  }

  function renderActivity(items, keepCount) {
    activityCache = Array.isArray(items) ? items : [];
    if (!els.activity) return;

    els.activity.innerHTML = activityMarkup(activityCache);
    if (!keepCount && els.activityCount) {
      els.activityCount.textContent = activityCache.length
        ? activityCache.length + ' updates in your workspace'
        : 'No updates yet';
    }
    applyFilter();
  }

  function applyFilter() {
    if (!els.activity) return;
    var term = (els.search && els.search.value || '').trim().toLowerCase();
    var visible = 0;

    els.activity.querySelectorAll('.activity__item').forEach(function (item) {
      var haystack = item.textContent.toLowerCase();
      var match = !term || haystack.indexOf(term) !== -1;
      item.hidden = !match;
      if (match) visible += 1;
    });

    if (els.activityEmpty) els.activityEmpty.hidden = visible !== 0;
    if (els.activityCount) {
      els.activityCount.textContent = term
        ? visible + (visible === 1 ? ' matching update' : ' matching updates')
        : activityCache.length + ' updates in your workspace';
    }
  }

  function renderQuickActions(actions) {
    if (!els.quick || !Array.isArray(actions)) return;
    els.quick.innerHTML = actions.map(function (action) {
      return '' +
        '<button class="quick-action" type="button" data-action="' + Nova.escape(action.id) + '">' +
          '<span class="quick-action__icon">' + Nova.icon(action.icon) + '</span>' +
          '<span>' +
            '<span class="quick-action__label">' + Nova.escape(action.label) + '</span>' +
            '<span class="quick-action__hint">' + Nova.escape(action.hint) + '</span>' +
          '</span>' +
        '</button>';
    }).join('');
  }

  /* --------------------------------- data --------------------------------- */

  function load(showSkeleton) {
    if (showSkeleton && els.stats) els.stats.setAttribute('aria-busy', 'true');

    return Nova.api('/api/dashboard').then(function (result) {
      if (result.status === 401 || (result.ok && result.data.authenticated === false)) {
        window.location.replace('/login.html?next=dashboard');
        return;
      }
      if (!result.ok) {
        Nova.toast(result.data.message || 'Could not load your dashboard.', 'error');
        return;
      }

      var data = result.data;
      renderUser(data.user);
      if (els.today && data.today) els.today.textContent = data.today;
      if (els.summary && data.summary) els.summary.textContent = data.summary;
      renderStats(data.stats);
      renderQuickActions(data.quickActions);
      renderProgress(data.progress);
      renderActivity(data.activity);
      if (els.stats) els.stats.removeAttribute('aria-busy');
    });
  }

  /* ------------------------------- behaviour ------------------------------- */

  function runAction(id, button) {
    if (!id) return;
    Nova.setBusy(button, true, 'Working…');

    Nova.api('/api/actions', { method: 'POST', body: { action: id } }).then(function (result) {
      Nova.setBusy(button, false);

      if (!result.ok) {
        if (result.status === 401) {
          window.location.replace('/login.html?next=dashboard');
          return;
        }
        Nova.toast(result.data.message || 'That action could not be completed.', 'error');
        return;
      }

      Nova.toast(result.data.message || 'Done.');
      renderActivity(result.data.activity, true);
      load(false);
    });
  }

  if (els.quick) {
    els.quick.addEventListener('click', function (event) {
      var button = event.target.closest('[data-action]');
      if (button) runAction(button.getAttribute('data-action'), button);
    });
  }

  if (els.search) {
    els.search.addEventListener('input', applyFilter);
  }

  if (els.refresh) {
    els.refresh.addEventListener('click', function () {
      Nova.setBusy(els.refresh, true, 'Refreshing…');
      load(false).then(function () {
        Nova.setBusy(els.refresh, false);
        Nova.toast('Dashboard refreshed.');
      });
    });
  }

  if (els.download) {
    els.download.addEventListener('click', function () {
      runAction('report', els.download);
    });
  }

  if (els.notify) {
    els.notify.addEventListener('click', function () {
      Nova.toast('You are all caught up — no new notifications.');
      var dot = els.notify.querySelector('.icon-btn__dot');
      if (dot) dot.hidden = true;
    });
  }

  if (els.settings) {
    els.settings.addEventListener('click', function () {
      Nova.toast('Workspace settings are coming soon.');
    });
  }

  if (els.signout) {
    els.signout.addEventListener('click', function () {
      Nova.setBusy(els.signout, true, 'Signing out…');
      Nova.api('/api/logout', { method: 'POST' }).then(function () {
        sessionStorage.setItem('nova.flash', 'You have been signed out.');
        window.location.assign('/index.html');
      });
    });
  }

  /* --------------------------- responsive sidebar -------------------------- */

  function closeSidebar() {
    if (!els.sidebar) return;
    els.sidebar.classList.remove('is-open');
    document.body.classList.remove('nav-open');
    if (els.scrim) els.scrim.hidden = true;
    if (els.sidebarToggle) els.sidebarToggle.setAttribute('aria-expanded', 'false');
  }

  if (els.sidebarToggle && els.sidebar) {
    els.sidebarToggle.addEventListener('click', function () {
      var open = els.sidebar.classList.toggle('is-open');
      document.body.classList.toggle('nav-open', open);
      els.sidebarToggle.setAttribute('aria-expanded', String(open));
      if (els.scrim) els.scrim.hidden = !open;
    });
  }

  if (els.scrim) els.scrim.addEventListener('click', closeSidebar);

  document.querySelectorAll('[data-sidebar-link]').forEach(function (link) {
    link.addEventListener('click', function () {
      document.querySelectorAll('[data-sidebar-link]').forEach(function (other) {
        other.classList.remove('is-active');
      });
      link.classList.add('is-active');
      closeSidebar();
    });
  });

  document.addEventListener('keydown', function (event) {
    if (event.key === 'Escape') closeSidebar();
  });

  /* --------------------------------- start --------------------------------- */

  var flash = sessionStorage.getItem('nova.flash');
  if (flash) {
    sessionStorage.removeItem('nova.flash');
    Nova.toast(flash);
  }

  load(true);
})();
