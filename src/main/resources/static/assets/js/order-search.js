(() => {
  const panel = document.querySelector('[data-order-search]');
  if (!panel) return;

  const form = panel.closest('form');
  const rules = panel.querySelector('[data-order-rules]');
  const template = panel.querySelector('[data-order-rule-template]');
  const add = panel.querySelector('[data-order-add]');
  const preview = panel.querySelector('[data-order-preview]');
  const comparisonLabels = {
    PROVINCE: ['Trong khu vực'],
    STATUS: ['Là'],
    AMOUNT: ['Bằng', 'Nhỏ hơn', 'Lớn hơn'],
    DATE: ['Đúng ngày', 'Trước ngày', 'Sau ngày'],
  };
  const currency = new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND', maximumFractionDigits: 2 });

  function updatePreview() {
    const conditions = [...rules.children].map(row => row.describeRule()).filter(Boolean);
    const description = conditions.reduce((previous, { join, text }) => {
      if (!previous) return { text, combined: false };
      const left = previous.combined ? `(${previous.text})` : previous.text;
      return { text: `${left} ${join} ${text}`, combined: true };
    }, null);
    preview.hidden = !description;
    preview.textContent = description ? `Điều kiện đã chọn: ${description.text}` : '';
  }

  function updateRows() {
    [...rules.children].forEach((row, index) => {
      row.querySelector('[data-order-join-label]').style.visibility = index === 0 ? 'hidden' : '';
    });
    add.disabled = rules.children.length >= 10;
    updatePreview();
  }

  function addRule(encoded = 'AND|PROVINCE|EQ|') {
    const [joinValue, fieldValue, operatorValue, ...valueParts] = encoded.split('|');
    const row = template.content.firstElementChild.cloneNode(true);
    const join = row.querySelector('[data-order-join]');
    const field = row.querySelector('[data-order-field]');
    const operator = row.querySelector('[data-order-operator]');
    const input = row.querySelector('[data-order-value]');
    const status = row.querySelector('[data-order-status]');
    const provincePicker = row.querySelector('[data-province-picker]');
    const provinceSelect = window.initProvincePicker(provincePicker);

    function updateField() {
      const province = field.value === 'PROVINCE';
      const isStatus = field.value === 'STATUS';
      comparisonLabels[field.value].forEach((label, index) => {
        operator.options[index].textContent = label;
      });
      const equalityOnly = province || isStatus;
      [...operator.options].slice(1).forEach(option => {
        option.hidden = equalityOnly;
        option.disabled = equalityOnly;
      });
      if (equalityOnly) operator.value = 'EQ';
      status.classList.toggle('d-none', !isStatus);
      status.disabled = !isStatus;
      provincePicker.classList.toggle('d-none', !province);
      provinceSelect.input.disabled = !province;
      input.classList.toggle('d-none', isStatus || province);
      input.disabled = isStatus || province;
      input.type = field.value === 'AMOUNT' ? 'number' : field.value === 'DATE' ? 'date' : 'text';
      input.maxLength = 100;
      input.placeholder = field.value === 'AMOUNT' ? 'Ví dụ: 500000' : '';
      input.min = field.value === 'AMOUNT' ? '0' : '';
      input.max = field.value === 'AMOUNT' ? '999999999999.99' : '';
      input.step = field.value === 'AMOUNT' ? '0.01' : '';
    }

    join.value = joinValue;
    field.value = fieldValue;
    operator.value = operatorValue;
    updateField();
    const value = valueParts.join('|');
    if (field.value === 'STATUS') status.value = value;
    else if (field.value === 'PROVINCE') provinceSelect.setValue(value);
    else input.value = value;

    field.addEventListener('change', () => {
      input.value = '';
      status.selectedIndex = 0;
      provinceSelect.setValue('');
      updateField();
      (field.value === 'PROVINCE' ? provinceSelect.input : status.disabled ? input : status).focus();
    });
    row.querySelector('[data-order-remove]').addEventListener('click', () => {
      row.remove();
      updateRows();
      add.focus();
    });
    row.readRule = () => {
      const value = field.value === 'PROVINCE'
        ? provinceSelect.getValue()
        : (status.disabled ? input : status).value.trim();
      return value ? [join.value, field.value, operator.value, value].join('|') : '';
    };
    row.describeRule = () => {
      if (!row.readRule()) return null;
      const value = {
        PROVINCE: provinceSelect.getValue(),
        STATUS: status.selectedOptions[0]?.textContent,
        AMOUNT: input.value && currency.format(Number(input.value)),
        DATE: input.value.split('-').reverse().join('/'),
      }[field.value] ?? input.value.trim();
      const comparison = operator.selectedOptions[0].textContent.toLowerCase();
      return {
        join: join.value === 'OR' ? 'hoặc' : 'và',
        text: `${field.selectedOptions[0].textContent} ${comparison} ${value}`,
      };
    };
    rules.append(row);
    updateRows();
    return field;
  }

  const saved = [...panel.querySelectorAll('input[name="rule"]')];
  saved.forEach(control => addRule(control.value));
  if (!saved.length) addRule();
  add.addEventListener('click', () => addRule().focus());
  rules.addEventListener('input', updatePreview);
  rules.addEventListener('change', updatePreview);
  panel.querySelector('[data-order-clear]').addEventListener('click', () => {
    rules.replaceChildren();
    form.requestSubmit();
  });
  form.addEventListener('formdata', event => {
    event.formData.delete('rule');
    [...rules.children].map(row => row.readRule()).filter(Boolean).forEach(rule => {
      event.formData.append('rule', rule);
    });
  });
})();
