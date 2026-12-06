(() => {
  let nextId = 0;
  const key = value => value.normalize('NFD').toLowerCase().replace(/[\u0300-\u036f]/g, '')
    .replace(/đ/g, 'd').replace(/[^a-z0-9]/g, '');
  const aliases = { hn: 'hanoi', tphn: 'hanoi', hcm: 'thanhphohochiminh', tphcm: 'thanhphohochiminh', hochiminh: 'thanhphohochiminh', tphochiminh: 'thanhphohochiminh' };

  function init(root) {
    if (!root) return null;
    if (root._provincePickerApi) return root._provincePickerApi;
    const input = root.querySelector('[data-province-input]');
    const list = root.querySelector('[data-province-options]');
    const toggle = root.querySelector('[data-province-toggle]');
    const empty = root.querySelector('[data-province-empty]');
    const options = [...list.querySelectorAll('[data-province-option]')];
    const values = options.map(option => option.textContent.trim());
    const keys = values.map(key);
    let active = -1;
    let visible = [];
    let selected = '';
    list.id = `province-options-${++nextId}`;
    input.setAttribute('aria-controls', list.id);
    options.forEach((option, index) => { option.id = `${list.id}-${index}`; });

    function setActive(index) {
      active = index;
      visible.forEach((option, i) => option.classList.toggle('active', i === active));
      if (visible[active]) {
        input.setAttribute('aria-activedescendant', visible[active].id);
        visible[active].scrollIntoView({ block: 'nearest' });
      } else input.removeAttribute('aria-activedescendant');
    }

    function show(all = false) {
      const query = key(input.value);
      const term = Object.hasOwn(aliases, query) ? aliases[query] : query;
      visible = options.filter((option, index) => {
        const matches = all || keys[index].includes(term);
        option.classList.toggle('d-none', !matches);
        option.setAttribute('aria-selected', String(values[index] === selected));
        return matches;
      });
      empty.classList.toggle('d-none', visible.length > 0);
      list.classList.add('show');
      input.setAttribute('aria-expanded', 'true');
      setActive(-1);
    }

    function close() {
      setActive(-1);
      list.classList.remove('show');
      input.setAttribute('aria-expanded', 'false');
    }

    function setValue(value) {
      const raw = (value || '').trim();
      if (!raw) {
        selected = '';
        input.value = '';
        input.setCustomValidity('');
        close();
        return;
      }
      const normalized = key(raw);
      const term = Object.hasOwn(aliases, normalized) ? aliases[normalized] : normalized;
      const index = keys.indexOf(term);
      // Keep an existing filter from an older URL until the user edits it.
      selected = index >= 0 ? values[index] : raw;
      input.value = selected;
      input.setCustomValidity('');
      close();
    }

    function select(option) {
      setValue(option.textContent.trim());
      input.focus();
      input.dispatchEvent(new Event('change', { bubbles: true }));
    }

    input.addEventListener('input', () => {
      selected = '';
      input.setCustomValidity(input.value ? 'Vui lòng chọn tỉnh/thành trong danh sách.' : '');
      show();
    });
    input.addEventListener('click', () => show(input.value === selected));
    input.addEventListener('keydown', event => {
      if (event.key === 'ArrowDown' || event.key === 'ArrowUp') {
        event.preventDefault();
        if (!list.classList.contains('show')) show(input.value === selected);
        if (visible.length) setActive(event.key === 'ArrowDown'
          ? Math.min(active + 1, visible.length - 1)
          : active <= 0 ? visible.length - 1 : active - 1);
      } else if (event.key === 'Escape' && list.classList.contains('show')) {
        event.preventDefault();
        close();
      } else if (event.key === 'Enter' && list.classList.contains('show') && visible.length) {
        event.preventDefault();
        select(visible[active < 0 ? 0 : active]);
      }
    });
    toggle.addEventListener('click', () => {
      if (list.classList.contains('show')) close();
      else {
        input.focus();
        show(true);
      }
    });
    list.addEventListener('mousedown', event => event.preventDefault());
    list.addEventListener('click', event => {
      const option = event.target.closest('[data-province-option]');
      if (option) select(option);
    });
    root.addEventListener('focusout', event => {
      if (!root.contains(event.relatedTarget)) close();
    });

    setValue(input.value);
    const api = { input, setValue, getValue: () => selected };
    root._provincePickerApi = api;
    return api;
  }

  window.initProvincePicker = init;
  document.querySelectorAll('[data-province-picker]').forEach(init);
})();
