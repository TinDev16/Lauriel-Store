document.addEventListener('DOMContentLoaded', () => {
  const menu = document.querySelector('[data-store-menu]');
  const nav = document.querySelector('[data-store-nav]');
  if (menu && nav) menu.addEventListener('click', () => nav.classList.toggle('open'));
  const headerSearch = document.querySelector('[data-store-search]');
  const searchToggle = headerSearch?.querySelector('[data-store-search-toggle]');
  const searchPanel = headerSearch?.querySelector('[data-store-search-panel]');
  const closeHeaderSearch = () => {
    if (!headerSearch || !searchToggle) return;
    headerSearch.classList.remove('open');
    searchToggle.setAttribute('aria-expanded', 'false');
  };
  if (headerSearch && searchToggle && searchPanel) {
    searchToggle.addEventListener('click', () => {
      const open = !headerSearch.classList.contains('open');
      headerSearch.classList.toggle('open', open);
      searchToggle.setAttribute('aria-expanded', String(open));
      if (open) window.setTimeout(() => searchPanel.querySelector('input[name="keyword"]')?.focus(), 0);
    });
    document.addEventListener('click', event => {
      if (!headerSearch.contains(event.target)) closeHeaderSearch();
    });
    document.addEventListener('keydown', event => {
      if (event.key === 'Escape') { closeHeaderSearch(); searchToggle.focus(); }
    });
  }
  document.querySelectorAll('[data-clear-search]').forEach(button => button.addEventListener('click', () => {
    const input = button.closest('form')?.querySelector('input[name="keyword"]'); if (input) { input.value = ''; input.form.submit(); }
  }));
  const filterPanel = document.querySelector('[data-filter-panel]');
  if (filterPanel) {
    document.querySelectorAll('[data-filter-toggle]').forEach(toggle =>
      toggle.addEventListener('click', () => filterPanel.classList.toggle('open'))
    );
  }
  const priceRangeBox = document.querySelector('[data-price-range]');
  if (priceRangeBox) {
    const minRange = priceRangeBox.querySelector('[data-price-min-range]');
    const maxRange = priceRangeBox.querySelector('[data-price-max-range]');
    const minInput = priceRangeBox.querySelector('[data-price-min-input]');
    const maxInput = priceRangeBox.querySelector('[data-price-max-input]');
    const minLabel = priceRangeBox.querySelector('[data-price-min-label]');
    const maxLabel = priceRangeBox.querySelector('[data-price-max-label]');
    const fillBar = priceRangeBox.querySelector('[data-price-fill]');
    const maxLimit = Number(priceRangeBox.dataset.maxLimit || maxRange?.max || 2000000);
    const fmt = v => new Intl.NumberFormat('vi-VN', { maximumFractionDigits: 0 }).format(v) + ' ₫';

    const syncPriceRange = (source) => {
      if (!minRange || !maxRange) return;
      let minVal = Number(minRange.value || 0);
      let maxVal = Number(maxRange.value || maxLimit);
      if (minVal > maxVal) {
        if (source === 'min') {
          minVal = maxVal;
          minRange.value = String(minVal);
        } else {
          maxVal = minVal;
          maxRange.value = String(maxVal);
        }
      }
      if (minLabel) minLabel.textContent = fmt(minVal);
      if (maxLabel) maxLabel.textContent = fmt(maxVal);
      if (fillBar && maxLimit > 0) {
        const leftPct = Math.max(0, Math.min(100, (minVal / maxLimit) * 100));
        const rightPct = Math.max(0, Math.min(100, (maxVal / maxLimit) * 100));
        fillBar.style.left = `${leftPct}%`;
        fillBar.style.width = `${Math.max(0, rightPct - leftPct)}%`;
      }
      if (minInput) minInput.value = minVal > 0 ? String(minVal) : '';
      if (maxInput) maxInput.value = maxVal < maxLimit ? String(maxVal) : '';
    };

    minRange?.addEventListener('input', () => syncPriceRange('min'));
    maxRange?.addEventListener('input', () => syncPriceRange('max'));
    syncPriceRange();
  }
  document.querySelectorAll('[data-cart-variant-form]').forEach(form => {
    const sizeSelect = form.querySelector('[data-cart-size-select]');
    const colorSelect = form.querySelector('[data-cart-color-select]');
    const newVariantInput = form.querySelector('[data-new-variant-input]');
    const oldVariantId = form.querySelector('input[name="oldVariantId"]')?.value;
    const options = [...form.querySelectorAll('[data-cart-variant-opt]')].map(node => ({
      variantId: node.dataset.variantId,
      sizeId: node.dataset.sizeId,
      sizeName: node.dataset.sizeName,
      colorId: node.dataset.colorId,
      colorName: node.dataset.colorName,
      stock: Number(node.dataset.stock || 0)
    }));
    if (!sizeSelect || !colorSelect || !newVariantInput || !options.length) return;

    const currentSize = sizeSelect.dataset.currentSize;
    const currentColor = colorSelect.dataset.currentColor;

    const uniqueSizes = [];
    const seenSize = new Set();
    options.forEach(o => {
      if (!seenSize.has(o.sizeId)) {
        seenSize.add(o.sizeId);
        uniqueSizes.push({ id: o.sizeId, name: o.sizeName });
      }
    });

    const uniqueColors = [];
    const seenColor = new Set();
    options.forEach(o => {
      if (!seenColor.has(o.colorId)) {
        seenColor.add(o.colorId);
        uniqueColors.push({ id: o.colorId, name: o.colorName });
      }
    });

    const renderSelects = (selectedSize, selectedColor) => {
      sizeSelect.innerHTML = '';
      uniqueSizes.forEach(s => {
        const hasStock = options.some(o => o.sizeId === s.id && o.stock > 0);
        const opt = document.createElement('option');
        opt.value = s.id;
        opt.textContent = hasStock ? s.name : `${s.name} (Hết)`;
        opt.disabled = !hasStock && s.id !== selectedSize;
        opt.selected = s.id === selectedSize;
        sizeSelect.appendChild(opt);
      });

      colorSelect.innerHTML = '';
      uniqueColors.forEach(c => {
        const matchForSize = options.some(o => o.sizeId === selectedSize && o.colorId === c.id && o.stock > 0);
        const anyStock = options.some(o => o.colorId === c.id && o.stock > 0);
        const opt = document.createElement('option');
        opt.value = c.id;
        opt.textContent = matchForSize ? c.name : `${c.name} (Hết)`;
        opt.disabled = !anyStock && c.id !== selectedColor;
        opt.selected = c.id === selectedColor;
        colorSelect.appendChild(opt);
      });

      sizeSelect.disabled = uniqueSizes.length <= 1;
      colorSelect.disabled = uniqueColors.length <= 1;
    };

    renderSelects(currentSize, currentColor);

    const submitVariantChange = (changedBy) => {
      let targetSize = sizeSelect.value;
      let targetColor = colorSelect.value;
      let match = options.find(o => o.sizeId === targetSize && o.colorId === targetColor && o.stock > 0);

      if (!match) {
        if (changedBy === 'size') {
          match = options.find(o => o.sizeId === targetSize && o.stock > 0);
        } else {
          match = options.find(o => o.colorId === targetColor && o.stock > 0);
        }
      }

      if (!match) {
        showStoreToast('Phân loại này hiện tạm hết hàng.', 'error', 1800);
        renderSelects(currentSize, currentColor);
        return;
      }

      if (match.variantId === oldVariantId) {
        renderSelects(match.sizeId, match.colorId);
        return;
      }

      newVariantInput.value = match.variantId;
      form.submit();
    };

    sizeSelect.addEventListener('change', () => submitVariantChange('size'));
    colorSelect.addEventListener('change', () => submitVariantChange('color'));
  });
  document.querySelectorAll('[data-dismiss-alert]').forEach(button => button.addEventListener('click', () => button.closest('.store-toast')?.remove()));
  document.querySelectorAll('[data-cart-auto-update]').forEach(form => {
    const input = form.querySelector('input[name="quantity"]');
    const status = form.querySelector('[data-cart-update-status]');
    let timer;

    const normalizedQuantity = () => {
      const minimum = Number(input.min || 1);
      const maximum = Number(input.max || Number.MAX_SAFE_INTEGER);
      const current = Number(input.value);
      if (!Number.isFinite(current)) return null;
      return Math.max(minimum, Math.min(maximum, Math.trunc(current)));
    };
    const submitUpdate = async () => {
      const rawCurrent = Number(input.value);
      const maximum = Number(input.max || Number.MAX_SAFE_INTEGER);
      const quantity = normalizedQuantity();
      if (quantity === null) return;
      if (Number.isFinite(rawCurrent) && Math.trunc(rawCurrent) > maximum && typeof showStoreToast === 'function') {
        showStoreToast(`Số lượng vượt tồn kho, đã điều chỉnh về tối đa ${new Intl.NumberFormat('vi-VN').format(maximum)} sản phẩm.`, 'error', 2500);
      }
      input.value = quantity;
      if (String(quantity) === input.dataset.originalQuantity || form.dataset.submitting === 'true') return;

      window.clearTimeout(timer);
      form.dataset.submitting = 'true';
      form.setAttribute('aria-busy', 'true');
      const buttons = form.querySelectorAll('button');
      buttons.forEach(button => { button.disabled = true; });
      if (status) status.textContent = 'Đang cập nhật…';

      try {
        const res = await fetch(form.action, {
          method: 'POST',
          headers: {
            'X-Requested-With': 'XMLHttpRequest',
            'Accept': 'application/json'
          },
          body: new FormData(form)
        });
        const data = await res.json().catch(() => null);
        if (res.ok && data?.success) {
          const confirmedQty = data.itemQuantity ?? quantity;
          input.value = confirmedQty;
          input.dataset.originalQuantity = String(confirmedQty);

          const itemCard = form.closest('.store-cart-item');
          const itemSub = itemCard?.querySelector('[data-cart-item-subtotal]');
          if (itemSub && data.itemSubtotalFormatted) itemSub.textContent = data.itemSubtotalFormatted;

          const sumSub = document.querySelector('[data-cart-summary-subtotal]');
          if (sumSub && data.cartSubtotalFormatted) sumSub.textContent = data.cartSubtotalFormatted;

          const totalQtyEl = document.querySelector('[data-cart-total-qty]');
          if (totalQtyEl && data.cartCount !== undefined) {
            totalQtyEl.textContent = `${new Intl.NumberFormat('vi-VN').format(data.cartCount)} sản phẩm`;
          }

          if (data.cartCount !== undefined) updateStoreCartBadge(data.cartCount);

          const promoBox = document.querySelector('[data-cart-promo-box]');
          if (promoBox) {
            if (data.suggestion) {
              promoBox.hidden = false;
              const rem = promoBox.querySelector('[data-promo-remaining]');
              const nameEl = promoBox.querySelector('[data-promo-name]');
              const pctEl = promoBox.querySelector('[data-promo-percent]');
              const progEl = promoBox.querySelector('[data-promo-progress]');
              const curEl = promoBox.querySelector('[data-promo-current]');
              const minEl = promoBox.querySelector('[data-promo-min]');
              if (rem) rem.textContent = data.suggestion.remainingAmountFormatted;
              if (nameEl) nameEl.textContent = data.suggestion.promotionName;
              if (pctEl) pctEl.textContent = data.suggestion.discountPercent;
              if (progEl) progEl.style.width = `${data.suggestion.progressPercent}%`;
              if (curEl) curEl.textContent = data.suggestion.currentSubtotalFormatted;
              if (minEl) minEl.textContent = data.suggestion.minOrderAmountFormatted;
            } else {
              promoBox.hidden = true;
            }
          }
          if (status) status.textContent = '';
        } else {
          input.value = input.dataset.originalQuantity || quantity;
          if (typeof showStoreToast === 'function') {
            showStoreToast(data?.message || 'Không thể cập nhật số lượng.', 'error');
          }
        }
      } catch (e) {
        input.value = input.dataset.originalQuantity || quantity;
        if (typeof showStoreToast === 'function') {
          showStoreToast('Lỗi kết nối khi cập nhật giỏ hàng.', 'error');
        }
      } finally {
        form.dataset.submitting = 'false';
        form.removeAttribute('aria-busy');
        buttons.forEach(button => { button.disabled = false; });
      }
    };
    const scheduleUpdate = delay => {
      window.clearTimeout(timer);
      timer = window.setTimeout(submitUpdate, delay);
    };

    form.querySelectorAll('[data-cart-minus],[data-cart-plus]').forEach(button => button.addEventListener('click', () => {
      const quantity = normalizedQuantity() ?? Number(input.min || 1);
      const delta = button.hasAttribute('data-cart-plus') ? 1 : -1;
      input.value = quantity + delta;
      input.value = normalizedQuantity();
      scheduleUpdate(180);
    }));
    input.addEventListener('input', () => {
      if (input.value !== '' && input.checkValidity()) scheduleUpdate(550);
    });
    input.addEventListener('change', () => scheduleUpdate(0));
    form.addEventListener('submit', e => {
      e.preventDefault();
      submitUpdate();
    });
  });
  const addressBook = document.querySelector('[data-checkout-addresses]');
  if (addressBook) {
    const addressInput = addressBook.querySelector('[data-shipping-address]');
    const provincePicker = addressBook.querySelector('[data-province-picker]');
    const provinceInput = addressBook.querySelector('[data-province-input]');
    const provinceOptions = provincePicker ? [...provincePicker.querySelectorAll('[data-province-option]')] : [];
    const addressSelect = addressBook.querySelector('[data-address-select]');
    const addressListbox = addressBook.querySelector('[data-address-listbox]');
    let savedAddresses = addressSelect ? [...addressSelect.querySelectorAll('[data-saved-address]')] : [];
    const editor = addressBook.querySelector('[data-address-editor]');
    const editorTitle = addressBook.querySelector('[data-address-editor-title]');
    const confirmedBadge = addressBook.querySelector('[data-address-confirmed]');
    const editButton = addressBook.querySelector('[data-address-edit]');
    const confirmButton = addressBook.querySelector('[data-address-confirm]');
    const cancelButton = addressBook.querySelector('[data-address-cancel]');
    const addressHelp = addressBook.querySelector('[data-address-help]');
    const prompt = addressBook.querySelector('[data-save-address-prompt]');
    const promptTitle = addressBook.querySelector('[data-save-address-title]');
    const promptDescription = addressBook.querySelector('[data-save-address-description]');
    const saveAddress = addressBook.querySelector('[data-save-address]');
    const saveOption = addressBook.querySelector('[data-save-address-option]');
    const defaultAddress = addressBook.querySelector('[data-default-address]');
    const defaultOption = addressBook.querySelector('[data-default-address-option]');
    let hasSaved = addressBook.dataset.hasSaved === 'true';
    const normalizeAddress = value => (value || '').trim().replace(/\s+/g, ' ').toLocaleLowerCase('vi');
    const setProvinceValue = value => {
      if (!provinceInput) return;
      const api = provincePicker?._provincePickerApi || (typeof window.initProvincePicker === 'function' ? window.initProvincePicker(provincePicker) : null);
      if (api) {
        api.setValue(value || '');
      } else {
        provinceInput.value = value || '';
        provinceInput.setCustomValidity('');
      }
    };
    let confirmedValue = (addressInput?.value || '').trim();
    let confirmedProvince = (provinceInput?.value || '').trim();
    let confirmed = addressBook.dataset.initialConfirmed === 'true' && confirmedValue.length > 0;
    let editing = !confirmed;
    let selectionBeforeEdit = addressSelect?.value || '';
    let lastSelected = selectionBeforeEdit;
    let pending = false;
    let feedbackMessage = '';
    let feedbackError = false;

    const matchedAddress = () => savedAddresses.find(option =>
      normalizeAddress(option.dataset.savedAddress) === normalizeAddress(addressInput?.value));

    const resetPreferences = () => {
      if (saveAddress) saveAddress.checked = false;
      if (defaultAddress) defaultAddress.checked = false;
    };

    const updatePreferences = () => {
      if (!prompt) return;
      const matched = confirmed ? matchedAddress() : null;
      const matchedIsDefault = matched?.dataset.defaultAddress === 'true';
      const newAddress = confirmed && !matched;
      const canMakeDefault = confirmed && !!matched && !matchedIsDefault;
      prompt.hidden = !(newAddress || canMakeDefault);
      if (saveOption) saveOption.hidden = !newAddress;
      if (defaultOption) defaultOption.hidden = !(canMakeDefault || (newAddress && hasSaved && saveAddress?.checked));

      if (newAddress) {
        if (promptTitle) promptTitle.textContent = hasSaved
          ? 'Bạn muốn lưu thêm địa chỉ mới này?'
          : 'Bạn muốn lưu địa chỉ đầu tiên này?';
        if (promptDescription) promptDescription.textContent = hasSaved
          ? 'Địa chỉ sẽ được thêm vào danh sách để bạn chọn nhanh trong những lần mua sau.'
          : 'Lần mua sau bạn có thể chọn nhanh mà không cần nhập lại. Địa chỉ đầu tiên sẽ được đặt làm mặc định.';
      } else if (canMakeDefault) {
        if (promptTitle) promptTitle.textContent = 'Sử dụng địa chỉ này thường xuyên?';
        if (promptDescription) promptDescription.textContent = 'Bạn có thể đặt địa chỉ đang chọn làm địa chỉ mặc định cho lần mua sau.';
        if (saveAddress) saveAddress.checked = !!defaultAddress?.checked;
      } else {
        resetPreferences();
      }
    };

    const renderAddressState = () => {
      editor?.classList.toggle('is-editing', editing);
      editor?.classList.toggle('is-saving', pending);
      editor?.setAttribute('aria-busy', pending ? 'true' : 'false');
      if (addressInput) addressInput.readOnly = !editing;
      if (editorTitle) editorTitle.textContent = editing ? 'Chỉnh sửa địa chỉ nhận hàng' : 'Địa chỉ đang sử dụng';
      if (confirmedBadge) confirmedBadge.hidden = !confirmed || editing;
      if (editButton) editButton.hidden = editing || !confirmed;
      if (confirmButton) confirmButton.hidden = !editing;
      if (confirmButton) confirmButton.disabled = pending;
      if (editButton) editButton.disabled = pending;
      if (cancelButton) {
        cancelButton.hidden = !editing || !confirmedValue;
        cancelButton.disabled = pending;
      }
      if (addressHelp) {
        addressHelp.classList.toggle('is-error', feedbackError);
        addressHelp.textContent = pending ? 'Đang lưu địa chỉ…' : feedbackMessage || (editing
          ? 'Sau khi sửa, hãy nhấn Xác nhận địa chỉ để tiếp tục đặt hàng.'
          : 'Địa chỉ này đã được xác nhận và sẽ không mất khi tải lại trang.');
      }
      updatePreferences();
    };

    const startEditing = (clearAddress = false) => {
      if (clearAddress && addressInput) addressInput.value = '';
      if (clearAddress && provinceInput) setProvinceValue('');
      editing = true;
      confirmed = false;
      feedbackMessage = '';
      feedbackError = false;
      resetPreferences();
      renderAddressState();
      addressInput?.focus();
    };

    const refreshAddressOptions = (addresses, currentAddress) => {
      if (!addressSelect || !Array.isArray(addresses)) return;
      addressSelect.querySelectorAll('[data-saved-address]').forEach(option => option.remove());
      const newAddressOption = addressSelect.querySelector('option[value="new"]');
      addresses.forEach(address => {
        const option = document.createElement('option');
        option.value = String(address.addressId);
        option.dataset.savedAddress = address.address;
        option.dataset.savedProvince = address.province || '';
        option.dataset.defaultAddress = String(address.defaultAddress);
        option.textContent = address.address + (address.defaultAddress ? ' (Mặc định)' : '');
        addressSelect.insertBefore(option, newAddressOption);
      });
      savedAddresses = [...addressSelect.querySelectorAll('[data-saved-address]')];
      hasSaved = savedAddresses.length > 0;
      addressBook.dataset.hasSaved = String(hasSaved);
      if (addressListbox) addressListbox.hidden = !hasSaved;
      const matched = savedAddresses.find(option =>
        normalizeAddress(option.dataset.savedAddress) === normalizeAddress(currentAddress));
      addressSelect.value = matched?.value || 'new';
      lastSelected = addressSelect.value;
      selectionBeforeEdit = addressSelect.value;
    };

    const persistAddress = async (save = false, makeDefault = false) => {
      if (!addressInput || pending) return false;
      addressInput.value = addressInput.value.trim();
      if (!addressInput.reportValidity()) {
        if (save) resetPreferences();
        return false;
      }
      if (provinceInput) {
        provinceInput.value = provinceInput.value.trim();
        if (!makeDefault && !provinceInput.reportValidity()) {
          if (save) resetPreferences();
          return false;
        }
      }
      pending = true;
      feedbackMessage = '';
      feedbackError = false;
      renderAddressState();
      try {
        const body = new URLSearchParams({
          shippingAddress: addressInput.value,
          shippingProvince: provinceInput?.value || '',
          saveAddress: String(save),
          setAsDefault: String(makeDefault)
        });
        const headers = { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' };
        if (addressBook.dataset.csrfHeader && addressBook.dataset.csrfToken) {
          headers[addressBook.dataset.csrfHeader] = addressBook.dataset.csrfToken;
        }
        const response = await fetch(addressBook.dataset.confirmUrl, {
          method: 'POST', headers, body, credentials: 'same-origin'
        });
        if (!response.ok) throw new Error('Không thể lưu địa chỉ. Vui lòng thử lại.');
        const result = await response.json();
        addressInput.value = result.address;
        if (result.province !== undefined && provinceInput) {
          setProvinceValue(result.province);
        }
        confirmedValue = result.address;
        confirmedProvince = (provinceInput?.value || '').trim();
        confirmed = true;
        editing = false;
        refreshAddressOptions(result.addresses, result.address);
        feedbackMessage = makeDefault
          ? 'Đã đặt làm địa chỉ mặc định.'
          : (result.saved ? 'Đã lưu địa chỉ vào sổ địa chỉ.' : 'Đã xác nhận địa chỉ.');
        feedbackError = false;
        if (makeDefault || result.saved) {
          showStoreToast(feedbackMessage, 'success', 1800);
        }
        return true;
      } catch (error) {
        confirmed = false;
        editing = true;
        feedbackMessage = error.message || 'Không thể lưu địa chỉ. Vui lòng thử lại.';
        feedbackError = true;
        return false;
      } finally {
        pending = false;
        renderAddressState();
      }
    };

    addressSelect?.addEventListener('change', async () => {
      const selected = addressSelect.selectedOptions[0];
      if (selected?.value === 'new') {
        selectionBeforeEdit = lastSelected;
        startEditing(true);
        return;
      }
      if (selected?.dataset.savedAddress && addressInput) {
        addressInput.value = selected.dataset.savedAddress;
        setProvinceValue(selected.dataset.savedProvince || '');
        confirmedValue = addressInput.value.trim();
        confirmedProvince = (provinceInput?.value || '').trim();
        confirmed = true;
        editing = false;
        lastSelected = selected.value;
        selectionBeforeEdit = selected.value;
        resetPreferences();
        renderAddressState();
        await persistAddress(false, false);
      }
    });
    editButton?.addEventListener('click', () => {
      selectionBeforeEdit = addressSelect?.value || selectionBeforeEdit;
      startEditing(false);
    });
    confirmButton?.addEventListener('click', () => persistAddress(false, false));
    cancelButton?.addEventListener('click', () => {
      if (addressInput) addressInput.value = confirmedValue;
      if (provinceInput) setProvinceValue(confirmedProvince);
      if (addressSelect && selectionBeforeEdit) {
        addressSelect.value = selectionBeforeEdit;
        lastSelected = selectionBeforeEdit;
      }
      confirmed = confirmedValue.length > 0;
      editing = false;
      feedbackMessage = '';
      feedbackError = false;
      resetPreferences();
      renderAddressState();
    });
    addressInput?.addEventListener('input', () => {
      confirmed = false;
      prompt && (prompt.hidden = true);
      if (confirmedBadge) confirmedBadge.hidden = true;
      if (addressHelp) {
        addressHelp.classList.remove('is-error');
        addressHelp.textContent = 'Sau khi sửa, hãy nhấn Xác nhận địa chỉ để tiếp tục đặt hàng.';
      }
    });
    saveAddress?.addEventListener('change', async () => {
      if (!saveAddress.checked && defaultAddress) defaultAddress.checked = false;
      updatePreferences();
      if (saveAddress.checked) await persistAddress(true, !!defaultAddress?.checked);
    });
    defaultAddress?.addEventListener('change', async () => {
      if (defaultAddress.checked && saveAddress) saveAddress.checked = true;
      updatePreferences();
      if (defaultAddress.checked) await persistAddress(true, true);
    });
    document.querySelector('#checkout-form')?.addEventListener('submit', event => {
      if (confirmed && !editing && !pending) return;
      event.preventDefault();
      event.stopImmediatePropagation();
      if (addressHelp) {
        addressHelp.textContent = pending
          ? 'Vui lòng chờ hệ thống lưu địa chỉ.'
          : 'Vui lòng nhấn Xác nhận địa chỉ trước khi đặt hàng.';
        addressHelp.classList.add('is-error');
      }
      addressInput?.focus();
    });
    renderAddressState();
  }
  document.querySelectorAll('form[data-confirm]').forEach(form => form.addEventListener('submit', event => {
    if (!window.confirm(form.dataset.confirm)) event.preventDefault();
  }));
  document.querySelectorAll('[data-submit-once]').forEach(form => form.addEventListener('submit', () => {
    const button = form.querySelector('[data-submit-button]'); if (button) { button.disabled = true; button.classList.add('loading'); button.querySelector('span').textContent = 'Đang đặt hàng…'; }
  }));

  // Toast notification helper: delegates to unified window.showToast
  function showStoreToast(message, type = 'success', duration = 1500) {
    if (typeof window.showToast === 'function') {
      return window.showToast(message, type, duration);
    }
  }

  // Header cart badge update
  function updateStoreCartBadge(count) {
    const badgeText = count > 999 ? '999+' : String(count);
    const badgeTitle = `${new Intl.NumberFormat('vi-VN').format(count)} sản phẩm`;
    let badge = document.querySelector('.store-cart-badge');
    if (badge) {
      badge.textContent = badgeText;
      badge.title = badgeTitle;
      badge.style.display = count > 0 ? '' : 'none';
    } else if (count > 0) {
      const cartLink = document.querySelector('a[href="/shop/cart"]');
      if (cartLink) {
        badge = document.createElement('span');
        badge.className = 'store-cart-badge';
        badge.textContent = badgeText;
        badge.title = badgeTitle;
        cartLink.appendChild(badge);
      }
    }
  }

  // CSRF tokens
  function getCsrfInfo() {
    const tokenMeta = document.querySelector('meta[name="_csrf"]');
    const headerMeta = document.querySelector('meta[name="_csrf_header"]');
    const token = tokenMeta ? tokenMeta.getAttribute('content') : '';
    const header = headerMeta ? headerMeta.getAttribute('content') : 'X-CSRF-TOKEN';
    return { token, header };
  }

  // Handle Add to Cart from Product Card
  async function handleCardAddToCart(productId, quantity, button) {
    if (!productId) return;
    if (button) button.disabled = true;
    try {
      const { token, header } = getCsrfInfo();
      const formData = new FormData();
      formData.append('productId', productId);
      formData.append('quantity', quantity);
      if (token) formData.append('_csrf', token);

      const headers = {
        'X-Requested-With': 'XMLHttpRequest',
        'Accept': 'application/json'
      };
      if (token && header) headers[header] = token;

      const res = await fetch('/shop/cart/add', {
        method: 'POST',
        headers,
        body: formData
      });
      const data = await res.json().catch(() => null);
      if (res.ok && data?.success) {
        showStoreToast(data.message || 'Thêm vào giỏ hàng thành công!', 'success', 1500);
        if (data.cartCount !== undefined) updateStoreCartBadge(data.cartCount);
      } else {
        showStoreToast(data?.message || 'Không thể thêm vào giỏ hàng.', 'error', 1500);
      }
    } catch (err) {
      showStoreToast('Lỗi kết nối khi thêm vào giỏ hàng.', 'error', 1500);
    } finally {
      if (button) button.disabled = false;
    }
  }

  // Handle Buy Now from Product Card
  function handleCardBuyNow(productId, quantity) {
    if (!productId) return;
    const { token } = getCsrfInfo();
    const form = document.createElement('form');
    form.method = 'POST';
    form.action = '/shop/cart/buy-now';
    form.style.display = 'none';

    const pInput = document.createElement('input');
    pInput.type = 'hidden';
    pInput.name = 'productId';
    pInput.value = productId;
    form.appendChild(pInput);

    const qInput = document.createElement('input');
    qInput.type = 'hidden';
    qInput.name = 'quantity';
    qInput.value = quantity;
    form.appendChild(qInput);

    if (token) {
      const csrfInput = document.createElement('input');
      csrfInput.type = 'hidden';
      csrfInput.name = '_csrf';
      csrfInput.value = token;
      form.appendChild(csrfInput);
    }

    document.body.appendChild(form);
    form.submit();
  }

  // Delegate click for product card stepper & buttons
  document.addEventListener('click', event => {
    const minusBtn = event.target.closest('[data-card-qty-minus]');
    if (minusBtn) {
      const stepper = minusBtn.closest('.store-card-qty-stepper');
      const input = stepper?.querySelector('[data-card-qty-input]');
      if (input) {
        input.value = Math.max(1, Number(input.value || 1) - 1);
      }
      return;
    }

    const plusBtn = event.target.closest('[data-card-qty-plus]');
    if (plusBtn) {
      const stepper = plusBtn.closest('.store-card-qty-stepper');
      const input = stepper?.querySelector('[data-card-qty-input]');
      if (input) {
        input.value = Math.max(1, Number(input.value || 1) + 1);
      }
      return;
    }

    const addBtn = event.target.closest('[data-card-add-cart]');
    if (addBtn) {
      const card = addBtn.closest('[data-product-card]');
      const productId = addBtn.dataset.productId;
      const input = card?.querySelector('[data-card-qty-input]');
      const quantity = Math.max(1, Number(input?.value || 1));
      handleCardAddToCart(productId, quantity, addBtn);
      return;
    }

    const buyBtn = event.target.closest('[data-card-buy-now]');
    if (buyBtn) {
      const card = buyBtn.closest('[data-product-card]');
      const productId = buyBtn.dataset.productId;
      const input = card?.querySelector('[data-card-qty-input]');
      const quantity = Math.max(1, Number(input?.value || 1));
      handleCardBuyNow(productId, quantity);
      return;
    }
  });

  // Intercept standard Add-to-Cart form submits (e.g. from Product Detail page)
  document.addEventListener('submit', async event => {
    const form = event.target;
    if (form && form.action && form.action.includes('/shop/cart/add')) {
      event.preventDefault();
      const submitBtn = form.querySelector('[data-purchase-button], button[type="submit"]');
      if (submitBtn) submitBtn.disabled = true;
      try {
        const formData = new FormData(form);
        const { token, header } = getCsrfInfo();
        const headers = {
          'X-Requested-With': 'XMLHttpRequest',
          'Accept': 'application/json'
        };
        if (token && header && !formData.has('_csrf')) headers[header] = token;

        const res = await fetch(form.action, {
          method: 'POST',
          headers,
          body: formData
        });
        const data = await res.json().catch(() => null);
        if (res.ok && data?.success) {
          showStoreToast(data.message || 'Thêm vào giỏ hàng thành công!', 'success', 1500);
          if (data.cartCount !== undefined) updateStoreCartBadge(data.cartCount);
        } else {
          showStoreToast(data?.message || 'Không thể thêm vào giỏ hàng.', 'error', 1500);
        }
      } catch (err) {
        showStoreToast('Lỗi kết nối khi thêm vào giỏ hàng.', 'error', 1500);
      } finally {
        if (submitBtn) submitBtn.disabled = false;
      }
    }
  });

  // Track recently viewed products in localStorage & cookie (works even without login)
  const detailMain = document.querySelector('[data-detail-product-id]');
  if (detailMain) {
    const pid = detailMain.dataset.detailProductId;
    if (pid) {
      try {
        let viewed = JSON.parse(localStorage.getItem('lauriel_viewed') || '[]');
        if (!Array.isArray(viewed)) viewed = [];
        viewed = [Number(pid), ...viewed.filter(id => Number(id) !== Number(pid))].slice(0, 12);
        localStorage.setItem('lauriel_viewed', JSON.stringify(viewed));
        document.cookie = `lauriel_viewed=${viewed.join('-')}; path=/; max-age=2592000; SameSite=Lax`;
      } catch (e) {}
    }
  }

  // Clear recently viewed button handler
  document.addEventListener('click', async event => {
    const clearBtn = event.target.closest('[data-clear-recently-viewed]');
    if (!clearBtn) return;
    clearBtn.disabled = true;
    try {
      localStorage.removeItem('lauriel_viewed');
      document.cookie = 'lauriel_viewed=; path=/; max-age=0; SameSite=Lax';

      const { token, header } = getCsrfInfo();
      const headers = { 'X-Requested-With': 'XMLHttpRequest' };
      if (token && header) headers[header] = token;

      await fetch('/shop/products/clear-recently-viewed', {
        method: 'POST',
        headers
      });

      const section = document.getElementById('recentlyViewedSection');
      if (section) {
        section.style.transition = 'opacity 0.3s ease, transform 0.3s ease';
        section.style.opacity = '0';
        section.style.transform = 'translateY(10px)';
        window.setTimeout(() => section.remove(), 300);
      }
      showStoreToast('Đã xóa lịch sử xem sản phẩm.', 'info');
    } catch (e) {
      showStoreToast('Không thể xóa lịch sử xem.', 'error');
    } finally {
      clearBtn.disabled = false;
    }
  });

  // Save scroll position and origin URL before navigating to a product detail page
  document.addEventListener('click', event => {
    const productLink = event.target.closest('a[href*="/shop/products/"]');
    if (!productLink) return;
    if (productLink.closest('[data-store-back]') || event.target.closest('button')) return;

    const card = productLink.closest('[data-product-card]');
    const pid = card?.dataset?.cardProductId ||
                productLink.getAttribute('href').split('/shop/products/')[1]?.split('?')[0];

    sessionStorage.setItem('store_return_url', window.location.href);
    sessionStorage.setItem('store_return_scroll_y', String(window.scrollY));
    if (pid) {
      sessionStorage.setItem('store_return_product_id', String(pid));
    }
  });

  // Back button handler on Product Detail page
  document.addEventListener('click', event => {
    const backBtn = event.target.closest('[data-store-back]');
    if (!backBtn) return;
    event.preventDefault();

    const returnUrl = sessionStorage.getItem('store_return_url');
    if (window.history.length > 1 && document.referrer && document.referrer.includes(window.location.host)) {
      window.history.back();
    } else if (returnUrl && !returnUrl.includes(window.location.pathname)) {
      window.location.href = returnUrl;
    } else {
      window.location.href = '/shop';
    }
  });

  // Restore exact scroll position when returning from product detail
  function tryRestoreProductScroll() {
    const returnUrl = sessionStorage.getItem('store_return_url');
    const savedY = sessionStorage.getItem('store_return_scroll_y');
    const targetPid = sessionStorage.getItem('store_return_product_id');

    if (returnUrl && window.location.href.split('#')[0] === returnUrl.split('#')[0] && savedY !== null) {
      const targetScroll = parseInt(savedY, 10);
      if (!isNaN(targetScroll)) {
        window.requestAnimationFrame(() => {
          window.scrollTo({ top: targetScroll, behavior: 'instant' });
        });
        window.setTimeout(() => {
          window.scrollTo({ top: targetScroll, behavior: 'instant' });
        }, 120);
      }

      if (targetPid) {
        window.setTimeout(() => {
          const card = document.getElementById(`product-card-${targetPid}`) ||
                       document.querySelector(`[data-card-product-id="${targetPid}"]`);
          if (card) {
            card.classList.add('store-card-returned');
            window.setTimeout(() => card.classList.remove('store-card-returned'), 1600);
          }
        }, 150);
      }

      sessionStorage.removeItem('store_return_scroll_y');
      sessionStorage.removeItem('store_return_product_id');
    }
  }

  window.addEventListener('pageshow', tryRestoreProductScroll);
  tryRestoreProductScroll();
});
