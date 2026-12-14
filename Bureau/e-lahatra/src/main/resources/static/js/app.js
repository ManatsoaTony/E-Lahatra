/* E-Lahatra : rafraîchissement automatique, confirmations, anti double envoi. Aucune dépendance. */
(function () {
    'use strict';

    var INTERVALLE_MS = 10000;

    // Confirmation avant les actions sensibles (boutons portant data-confirm).
    document.addEventListener('click', function (e) {
        var b = e.target.closest('[data-confirm]');
        if (b && !window.confirm(b.getAttribute('data-confirm'))) {
            e.preventDefault();
        }
    });

    // Évite le double envoi d'un formulaire (double clic, connexion lente).
    document.addEventListener('submit', function (e) {
        var f = e.target;
        if (e.defaultPrevented) { return; }
        if (f.getAttribute('data-envoye')) { e.preventDefault(); return; }
        f.setAttribute('data-envoye', '1');
        window.setTimeout(function () { f.removeAttribute('data-envoye'); }, 5000);
    });

    // Rafraîchissement automatique des zones [data-refresh] de la page.
    var racine = document.querySelector('[data-refresh-url]');
    var statut = document.getElementById('maj-statut');
    var zonePhrase = statut ? statut.parentNode : null;
    if (!racine) { return; }
    var url = racine.getAttribute('data-refresh-url');

    function afficher(ok) {
        if (!statut) { return; }
        if (ok) {
            statut.textContent = 'Actualisation automatique. Dernière mise à jour à ' +
                new Date().toLocaleTimeString('fr-FR') + '.';
            zonePhrase.classList.remove('maj-err');
        } else {
            statut.textContent = 'Connexion perdue : les informations affichées peuvent être périmées. Nouvelle tentative en cours.';
            zonePhrase.classList.add('maj-err');
        }
    }

    // Ne pas écraser ce que la personne est en train de saisir.
    function occupe(zone) {
        var a = document.activeElement;
        if (a && zone.contains(a) && /^(INPUT|TEXTAREA|SELECT)$/.test(a.tagName)) { return true; }
        return Array.prototype.some.call(zone.querySelectorAll('input, textarea'), function (i) {
            if (i.type === 'checkbox' || i.type === 'radio') { return i.checked !== i.defaultChecked; }
            return i.type !== 'hidden' && i.value !== i.defaultValue;
        });
    }

    function actualiser() {
        if (document.hidden) { return; }
        fetch(url, { cache: 'no-store', credentials: 'same-origin', headers: { 'X-Requested-With': 'fetch' } })
            .then(function (r) {
                if (r.redirected && r.url.indexOf('/agent/login') !== -1) { window.location.reload(); throw 'session'; }
                if (!r.ok) { throw new Error('http ' + r.status); }
                return r.text();
            })
            .then(function (html) {
                var doc = new DOMParser().parseFromString(html, 'text/html');
                document.querySelectorAll('[data-refresh]').forEach(function (zone) {
                    var neuve = doc.querySelector('[data-refresh="' + zone.getAttribute('data-refresh') + '"]');
                    if (neuve && !occupe(zone) && zone.innerHTML !== neuve.innerHTML) {
                        zone.innerHTML = neuve.innerHTML;
                    }
                });
                afficher(true);
            })
            .catch(function (err) { if (err !== 'session') { afficher(false); } });
    }

    var bouton = document.getElementById('maj-btn');
    if (bouton) { bouton.addEventListener('click', actualiser); }
    document.addEventListener('visibilitychange', function () { if (!document.hidden) { actualiser(); } });
    window.setInterval(actualiser, INTERVALLE_MS);
}());
