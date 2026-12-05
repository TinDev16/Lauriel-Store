document.addEventListener('DOMContentLoaded', () => {
  const root = document.querySelector('.store-purchase-panel');
  if (!root) return;

  const variants = [...root.querySelectorAll('.store-variant-data')].map(node => ({
    id: node.dataset.id,
    size: node.dataset.size,
    color: node.dataset.color,
    stock: Number(node.dataset.stock),
    price: Number(node.dataset.price),
    effective: Number(node.dataset.effective),
    promotion: node.dataset.promotion || ''
  }));

  let selectedSize = null;
  let selectedColor = null;

  const sizeButtons = [...root.querySelectorAll('[data-size]')];
  const colorButtons = [...root.querySelectorAll('[data-color]')];
  const sizeHelp = root.querySelector('[data-size-help]');
  const colorHelp = root.querySelector('[data-color-help]');
  const quantity = root.querySelector('[data-quantity]');

  const money = value => new Intl.NumberFormat('vi-VN', { maximumFractionDigits: 0 }).format(value) + ' ₫';

  function syncQuantity(variant) {
    if (!quantity) return;
    const maxStock = variant?.stock || 1;
    quantity.max = maxStock;
    quantity.value = Math.max(1, Math.min(Number(quantity.value || 1), maxStock));
    root.querySelectorAll('[data-quantity-input]').forEach(hidden => {
      hidden.value = quantity.value;
    });
  }

  function updateHelpLabels() {
    if (sizeHelp) {
      const btn = sizeButtons.find(b => b.dataset.size === selectedSize);
      sizeHelp.textContent = btn ? btn.textContent.trim() : 'Chọn kích cỡ';
    }
    if (colorHelp) {
      const btn = colorButtons.find(b => b.dataset.color === selectedColor);
      colorHelp.textContent = btn ? btn.textContent.trim() : 'Chọn màu sắc';
    }
  }

  function update() {
    colorButtons.forEach(button => {
      const restricted = !!selectedSize;
      const available = !restricted || variants.some(v => v.size === selectedSize && v.color === button.dataset.color && v.stock > 0);
      button.disabled = !available;
      if (!available && button.classList.contains('selected')) {
        button.classList.remove('selected');
        button.setAttribute('aria-pressed', 'false');
        selectedColor = null;
      }
    });

    sizeButtons.forEach(button => {
      const restricted = !!selectedColor;
      const available = !restricted || variants.some(v => v.color === selectedColor && v.size === button.dataset.size && v.stock > 0);
      button.disabled = !available;
      if (!available && button.classList.contains('selected')) {
        button.classList.remove('selected');
        button.setAttribute('aria-pressed', 'false');
        selectedSize = null;
      }
    });

    const variant = variants.find(v => v.size === selectedSize && v.color === selectedColor && v.stock > 0);
    const stockNode = root.querySelector('[data-stock]');
    if (stockNode) {
      stockNode.textContent = variant
        ? `${new Intl.NumberFormat('vi-VN').format(variant.stock)} sản phẩm`
        : (variants.some(v => v.stock > 0) ? 'Chọn phân loại' : 'Hết hàng');
    }

    root.querySelectorAll('[data-variant-input]').forEach(input => {
      input.value = variant?.id || '';
    });
    root.querySelectorAll('[data-purchase-button]').forEach(button => {
      button.disabled = !variant;
    });

    if (variant) {
      const effectiveNode = root.querySelector('[data-effective-price]');
      if (effectiveNode) effectiveNode.textContent = money(variant.effective);

      const original = root.querySelector('[data-original-price]');
      if (original) {
        original.hidden = variant.effective >= variant.price;
        original.textContent = money(variant.price);
      }

      const note = root.querySelector('[data-promotion]');
      if (note) {
        note.hidden = !variant.promotion;
        note.textContent = variant.promotion ? 'Đang áp dụng: ' + variant.promotion : '';
      }
    }

    updateHelpLabels();
    syncQuantity(variant);
  }

  function choose(buttons, button, key) {
    buttons.forEach(item => {
      item.classList.remove('selected');
      item.setAttribute('aria-pressed', 'false');
    });
    button.classList.add('selected');
    button.setAttribute('aria-pressed', 'true');
    if (key === 'size') selectedSize = button.dataset.size;
    else selectedColor = button.dataset.color;
    update();
  }

  [...sizeButtons, ...colorButtons].forEach(button => button.setAttribute('aria-pressed', 'false'));
  sizeButtons.forEach(button => button.addEventListener('click', () => choose(sizeButtons, button, 'size')));
  colorButtons.forEach(button => button.addEventListener('click', () => choose(colorButtons, button, 'color')));

  if (quantity) {
    quantity.addEventListener('input', () => {
      syncQuantity(variants.find(v => v.size === selectedSize && v.color === selectedColor));
    });
    root.querySelector('[data-qty-minus]')?.addEventListener('click', () => {
      quantity.value = Math.max(1, Number(quantity.value) - 1);
      quantity.dispatchEvent(new Event('input'));
    });
    root.querySelector('[data-qty-plus]')?.addEventListener('click', () => {
      quantity.value = Number(quantity.value) + 1;
      quantity.dispatchEvent(new Event('input'));
    });
  }

  document.querySelectorAll('[data-gallery-image]').forEach(button => {
    button.addEventListener('click', () => {
      const mainImg = document.querySelector('[data-main-image]');
      if (mainImg) mainImg.src = button.dataset.galleryImage;
      document.querySelectorAll('[data-gallery-image]').forEach(item => item.classList.remove('selected'));
      button.classList.add('selected');
    });
  });

  // Auto-select the first available in-stock variant so customer sees stock & can buy immediately
  const firstAvailable = variants.find(v => v.stock > 0);
  if (firstAvailable) {
    const sBtn = sizeButtons.find(b => b.dataset.size === firstAvailable.size);
    const cBtn = colorButtons.find(b => b.dataset.color === firstAvailable.color);
    if (sBtn) {
      sBtn.classList.add('selected');
      sBtn.setAttribute('aria-pressed', 'true');
      selectedSize = firstAvailable.size;
    }
    if (cBtn) {
      cBtn.classList.add('selected');
      cBtn.setAttribute('aria-pressed', 'true');
      selectedColor = firstAvailable.color;
    }
  }
  update();
});
