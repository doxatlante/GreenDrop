(function () {
  'use strict';

  // Меню на телефоне
  var burger = document.querySelector('.burger');
  var nav = document.getElementById('nav');
  if (burger && nav) {
    burger.addEventListener('click', function () {
      var open = nav.classList.toggle('is-open');
      burger.setAttribute('aria-expanded', open ? 'true' : 'false');
      burger.setAttribute('aria-label', open ? 'Закрыть меню' : 'Открыть меню');
    });
  }

  // Ползунок «до и после»
  document.querySelectorAll('.compare').forEach(function (box) {
    var range = box.querySelector('.compare__range');
    var top = box.querySelector('.compare__before');
    var line = box.querySelector('.compare__line');
    function update() {
      top.style.clipPath = 'inset(0 ' + (100 - range.value) + '% 0 0)';
      line.style.left = range.value + '%';
    }
    range.addEventListener('input', update);
    update();
  });

  // Форма заявки
  var form = document.getElementById('lead-form');
  if (!form) return;
  var area = form.elements.area;
  var areaLabel = document.getElementById('area-label');
  var done = document.getElementById('lead-done');
  var alertBox = document.getElementById('lead-alert');
  var submit = form.querySelector('[type=submit]');
  var submitText = submit.textContent;

  function sotki(n) {
    var a = n % 10, b = n % 100;
    var word = (a === 1 && b !== 11) ? 'сотка' : (a >= 2 && a <= 4 && (b < 12 || b > 14)) ? 'сотки' : 'соток';
    return n + ' ' + word;
  }
  area.addEventListener('input', function () { areaLabel.textContent = sotki(Number(area.value)); });

  // Кнопка в карточке пакета заранее выбирает услугу в форме
  document.querySelectorAll('[data-pick]').forEach(function (link) {
    link.addEventListener('click', function () {
      var radio = form.querySelector('input[name=service][value="' + link.getAttribute('data-pick') + '"]');
      if (radio) radio.checked = true;
    });
  });

  function clearErrors() {
    form.querySelectorAll('.error').forEach(function (e) { e.hidden = true; e.textContent = ''; });
    form.querySelectorAll('[aria-invalid]').forEach(function (e) { e.removeAttribute('aria-invalid'); });
    alertBox.hidden = true;
  }
  function showAlert(text) {
    alertBox.textContent = text;
    alertBox.hidden = false;
  }
  function showErrors(errors) {
    var first = null;
    Object.keys(errors).forEach(function (field) {
      var box = form.querySelector('[data-error-for="' + field + '"]');
      var input = form.elements[field];
      if (box) { box.textContent = errors[field]; box.hidden = false; }
      else showAlert(errors[field]);
      if (input && input.setAttribute) {
        input.setAttribute('aria-invalid', 'true');
        first = first || input;
      }
    });
    if (first && first.focus) first.focus();
  }

  form.addEventListener('submit', function (event) {
    event.preventDefault();
    clearErrors();
    var company = form.elements.company;
    var data = {
      service: form.elements.service.value,
      area: Number(area.value),
      name: form.elements.name.value,
      phone: form.elements.phone.value,
      contactMethod: form.elements.contactMethod.value,
      company: company ? company.value : null,
      comment: form.elements.comment.value,
      consent: form.elements.consent.checked,
      website: form.elements.website.value,
      page: location.pathname
    };
    submit.disabled = true;
    submit.textContent = 'Отправляем…';
    fetch('/api/leads', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    }).then(function (res) {
      return res.json().catch(function () { return {}; }).then(function (body) {
        if (res.ok) {
          form.hidden = true;
          done.hidden = false;
          done.querySelector('h3').focus();
        } else if (body.errors) {
          showErrors(body.errors);
        } else {
          showAlert(body.message || 'Заявка не отправилась. Попробуйте ещё раз или позвоните нам.');
        }
      });
    }).catch(function () {
      showAlert('Заявка не отправилась: нет связи с сайтом. Проверьте интернет или позвоните нам.');
    }).finally(function () {
      submit.disabled = false;
      submit.textContent = submitText;
    });
  });

  document.getElementById('lead-again').addEventListener('click', function () {
    form.reset();
    areaLabel.textContent = sotki(Number(area.value));
    done.hidden = true;
    form.hidden = false;
  });
})();
