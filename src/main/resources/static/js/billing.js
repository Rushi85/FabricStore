(function () {
	const picker = document.getElementById('itemPicker');
	const qtyInput = document.getElementById('qtyPicker');
	const tbody = document.getElementById('lines');
	const emptyRow = document.getElementById('emptyRow');
	const discount = document.getElementById('discount');
	const taxPercent = document.getElementById('taxPercent');
	const saveBtn = document.getElementById('saveBill');
	const money = v => '₹' + v.toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

	function recalc() {
		let subtotal = 0;
		tbody.querySelectorAll('tr[data-id]').forEach(row => {
			const price = parseFloat(row.dataset.price);
			const qty = parseFloat(row.querySelector('input[name=qty]').value) || 0;
			const amount = Math.round(price * qty * 100) / 100;
			row.querySelector('.amount').textContent = money(amount);
			subtotal += amount;
		});
		const disc = Math.min(parseFloat(discount.value) || 0, subtotal);
		const tax = Math.round((subtotal - disc) * (parseFloat(taxPercent.value) || 0)) / 100;
		document.getElementById('subtotal').textContent = money(subtotal);
		document.getElementById('taxAmount').textContent = money(tax);
		document.getElementById('total').textContent = money(subtotal - disc + tax);
		const count = tbody.querySelectorAll('tr[data-id]').length;
		emptyRow.style.display = count ? 'none' : '';
		saveBtn.disabled = count === 0;
	}

	function addLine() {
		const opt = picker.selectedOptions[0];
		const qty = parseFloat(qtyInput.value);
		if (!opt || !opt.value || !(qty > 0)) { picker.focus(); return; }
		const existing = tbody.querySelector('tr[data-id="' + opt.value + '"]');
		if (existing) {
			const input = existing.querySelector('input[name=qty]');
			input.value = Math.round((parseFloat(input.value) + qty) * 100) / 100;
		} else {
			const row = document.createElement('tr');
			row.dataset.id = opt.value;
			row.dataset.price = opt.dataset.price;
			row.innerHTML =
				'<td><input type="hidden" name="itemId"><div class="fw-semibold name"></div><div class="small text-muted sku"></div></td>' +
				'<td class="num price"></td>' +
				'<td><div class="input-group input-group-sm"><input class="form-control" type="number" name="qty" min="0.01" step="0.01"><span class="input-group-text unit"></span></div></td>' +
				'<td class="num amount"></td>' +
				'<td class="text-end"><button type="button" class="btn btn-sm btn-outline-danger remove" title="Remove"><i class="bi bi-x-lg"></i></button></td>';
			row.querySelector('input[name=itemId]').value = opt.value;
			row.querySelector('.name').textContent = opt.dataset.name;
			row.querySelector('.sku').textContent = opt.dataset.sku + ' · ' + opt.dataset.stock + ' ' + opt.dataset.unit + ' in stock';
			row.querySelector('.price').textContent = money(parseFloat(opt.dataset.price));
			row.querySelector('.unit').textContent = opt.dataset.unit;
			const q = row.querySelector('input[name=qty]');
			q.value = qty;
			q.max = opt.dataset.stock;
			q.addEventListener('input', recalc);
			row.querySelector('.remove').addEventListener('click', () => { row.remove(); recalc(); });
			tbody.appendChild(row);
		}
		picker.value = '';
		qtyInput.value = 1;
		recalc();
		picker.focus();
	}

	document.getElementById('addLine').addEventListener('click', addLine);
	qtyInput.addEventListener('keydown', e => { if (e.key === 'Enter') { e.preventDefault(); addLine(); } });
	picker.addEventListener('change', () => { if (picker.value) qtyInput.select(); });
	discount.addEventListener('input', recalc);
	taxPercent.addEventListener('input', recalc);
	document.getElementById('billForm').addEventListener('submit', () => { saveBtn.disabled = true; });
	recalc();
})();
