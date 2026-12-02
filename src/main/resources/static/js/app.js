(function () {
  'use strict';
  var $ = function (s, r) { return (r || document).querySelector(s); };
  var $$ = function (s, r) { return Array.prototype.slice.call((r || document).querySelectorAll(s)); };
  var money = function (n) { return Math.round(n).toString().replace(/\B(?=(\d{3})+(?!\d))/g, '.') + 'đ'; };

  /* CSRF: chèn token vào mọi biểu mẫu POST */
  var meta = $('meta[name="csrf"]');
  if (meta) {
    $$('form').forEach(function (f) {
      if ((f.getAttribute('method') || '').toLowerCase() !== 'post' || f.querySelector('input[name="_csrf"]')) return;
      var i = document.createElement('input');
      i.type = 'hidden'; i.name = '_csrf'; i.value = meta.content;
      f.appendChild(i);
    });
  }

  /* Menu di động + dropdown tài khoản */
  var mb = $('#menuBtn'), sb = $('#mainnav');
  if (mb && sb) mb.addEventListener('click', function () { sb.classList.toggle('open'); });
  var acct = $('#acct'), dd = $('#acctMenu');
  if (acct && dd) {
    acct.addEventListener('click', function (e) { e.preventDefault(); e.stopPropagation(); dd.classList.toggle('show'); });
    document.addEventListener('click', function (e) { if (!dd.contains(e.target)) dd.classList.remove('show'); });
  }

  /* Xác nhận trước khi thao tác nguy hiểm */
  document.addEventListener('submit', function (e) {
    var msg = e.target.getAttribute('data-confirm');
    if (msg && !window.confirm(msg)) e.preventDefault();
  });

  /* Hộp thoại nhập lý do (từ chối / gỡ tin / hủy đơn) */
  $$('[data-dialog]').forEach(function (b) {
    b.addEventListener('click', function () {
      var d = document.getElementById(b.getAttribute('data-dialog'));
      if (!d) return;
      var f = $('form', d);
      if (f && b.getAttribute('data-action')) f.setAttribute('action', b.getAttribute('data-action'));
      var t = $('[data-dialog-title]', d);
      if (t && b.getAttribute('data-title')) t.textContent = b.getAttribute('data-title');
      d.showModal();
    });
  });
  $$('[data-close]').forEach(function (b) { b.addEventListener('click', function () { b.closest('dialog').close(); }); });

  /* Thư viện ảnh ở trang chi tiết */
  var main = $('#galleryMain');
  $$('.thumbs button').forEach(function (b) {
    b.addEventListener('click', function () {
      if (main) main.src = b.getAttribute('data-src');
      $$('.thumbs button').forEach(function (x) { x.classList.remove('on'); });
      b.classList.add('on');
    });
  });

  /* Tính tạm tính khi thuê / mua */
  var rf = $('#rentForm');
  if (rf) {
    var price = Number(rf.getAttribute('data-price'));
    var calc = function () {
      var a = new Date(rf.elements.from.value), b = new Date(rf.elements.to.value);
      var q = Number(rf.elements.quantity ? rf.elements.quantity.value : 1) || 1;
      var days = Math.round((b - a) / 86400000) + 1;
      var ok = !isNaN(days) && days >= 1;
      $('#sumDays').textContent = ok ? days + ' ngày' : '—';
      $('#sumFee').textContent = ok ? money(days * price * q) : '—';
    };
    ['from', 'to', 'quantity'].forEach(function (n) { if (rf.elements[n]) rf.elements[n].addEventListener('input', calc); });
    calc();
  }
  var bf = $('#buyForm');
  if (bf) {
    var bp = Number(bf.getAttribute('data-price'));
    var bq = bf.elements.quantity;
    var upd = function () { $('#buyTotal').textContent = money(bp * (Number(bq.value) || 1)); };
    bq.addEventListener('input', upd); upd();
  }

  /* Tải ảnh sản phẩm: kéo thả, xem trước, xóa, đặt ảnh bìa */
  var up = $('#uploader'), input = $('#imgInput'), prev = $('#previews');
  if (up && input && prev) {
    var files = [];
    var max = Number(up.getAttribute('data-max'));
    var existing = function () { return $$('.pv.old:not(.removed)').length; };
    var sync = function () {
      var dt = new DataTransfer();
      files.forEach(function (f) { dt.items.add(f); });
      input.files = dt.files;
      $$('.pv.new', prev).forEach(function (n) { n.remove(); });
      files.forEach(function (f, i) {
        var d = document.createElement('div'); d.className = 'pv new';
        var im = document.createElement('img'); im.src = URL.createObjectURL(f); im.alt = f.name;
        var x = document.createElement('button'); x.type = 'button'; x.className = 'x'; x.textContent = '×'; x.title = 'Bỏ ảnh này';
        x.addEventListener('click', function () { files.splice(i, 1); sync(); });
        var l = document.createElement('div'); l.className = 'lbl';
        var s = document.createElement('span'); s.textContent = (existing() === 0 && i === 0) ? '★ Ảnh bìa' : 'Ảnh mới';
        l.appendChild(s);
        if (!(existing() === 0 && i === 0) && existing() === 0) {
          var c = document.createElement('button'); c.type = 'button'; c.textContent = 'Đặt làm bìa';
          c.style.cssText = 'background:none;border:0;color:#e3c07d;cursor:pointer;font-size:11px';
          c.addEventListener('click', function () { var t = files.splice(i, 1)[0]; files.unshift(t); sync(); });
          l.appendChild(c);
        }
        d.appendChild(im); d.appendChild(x); d.appendChild(l);
        prev.appendChild(d);
      });
      var left = max - existing() - files.length;
      var cnt = $('#imgCount'); if (cnt) cnt.textContent = Math.max(left, 0);
    };
    var add = function (list) {
      Array.prototype.forEach.call(list, function (f) {
        if (!/^image\//.test(f.type)) { alert('"' + f.name + '" không phải tệp ảnh.'); return; }
        if (f.size > 5 * 1024 * 1024) { alert('"' + f.name + '" vượt quá 5MB.'); return; }
        if (existing() + files.length >= max) { alert('Chỉ được tối đa ' + max + ' ảnh.'); return; }
        files.push(f);
      });
      sync();
    };
    input.addEventListener('change', function () { var l = Array.prototype.slice.call(input.files); files = files.slice(); add(l.filter(function (f) { return files.indexOf(f) < 0; })); });
    ['dragenter', 'dragover'].forEach(function (ev) { up.addEventListener(ev, function (e) { e.preventDefault(); up.classList.add('drag'); }); });
    ['dragleave', 'drop'].forEach(function (ev) { up.addEventListener(ev, function (e) { e.preventDefault(); up.classList.remove('drag'); }); });
    up.addEventListener('drop', function (e) { add(e.dataTransfer.files); });
    $$('.pv.old input[type=checkbox]').forEach(function (cb) {
      cb.addEventListener('change', function () { cb.closest('.pv').classList.toggle('removed', cb.checked); sync(); });
    });
    var pf = $('#productForm');
    if (pf) pf.addEventListener('submit', function (e) {
      if (existing() + files.length < 1) { e.preventDefault(); alert('Vui lòng tải lên ít nhất 1 ảnh sản phẩm.'); }
    });
    var typeSel = $('#typeSel'), depBox = $('#depositBox');
    if (typeSel && depBox) {
      var tg = function () { depBox.classList.toggle('hidden', typeSel.value !== 'RENT'); };
      typeSel.addEventListener('change', tg); tg();
    }
    sync();
  }

  /* Chữ ký tay trên hợp đồng */
  var pad = $('#signPad');
  if (pad) {
    var ctx = pad.getContext('2d'), drawing = false, dirty = false;
    var fit = function () { var r = pad.getBoundingClientRect(); pad.width = r.width; pad.height = r.height; ctx.strokeStyle = '#1b2a6b'; ctx.lineWidth = 2.6; ctx.lineCap = 'round'; ctx.lineJoin = 'round'; };
    fit();
    var pos = function (e) { var r = pad.getBoundingClientRect(), p = e.touches ? e.touches[0] : e; return { x: p.clientX - r.left, y: p.clientY - r.top }; };
    var start = function (e) { e.preventDefault(); drawing = true; dirty = true; var p = pos(e); ctx.beginPath(); ctx.moveTo(p.x, p.y); };
    var move = function (e) { if (!drawing) return; e.preventDefault(); var p = pos(e); ctx.lineTo(p.x, p.y); ctx.stroke(); };
    var stop = function () { drawing = false; };
    pad.addEventListener('mousedown', start); pad.addEventListener('mousemove', move); window.addEventListener('mouseup', stop);
    pad.addEventListener('touchstart', start, { passive: false }); pad.addEventListener('touchmove', move, { passive: false }); window.addEventListener('touchend', stop);
    var clear = $('#padClear');
    if (clear) clear.addEventListener('click', function () { ctx.clearRect(0, 0, pad.width, pad.height); dirty = false; });
    var sf = $('#signForm');
    if (sf) sf.addEventListener('submit', function (e) {
      if (!dirty) { if (!window.confirm('Bạn chưa vẽ chữ ký. Ký xác nhận bằng tài khoản của bạn?')) { e.preventDefault(); return; } sf.elements.signature.value = ''; return; }
      sf.elements.signature.value = pad.toDataURL('image/png');
    });
  }
  var pb = $('#printBtn'); if (pb) pb.addEventListener('click', function () { window.print(); });
})();
