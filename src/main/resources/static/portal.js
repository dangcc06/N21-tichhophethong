(() => {
  'use strict';

  const byId = (id) => document.getElementById('c1-' + id);
  const input = byId('input');
  const recent = new Map();
  const labels = { PAID: 'Đã nộp đủ', PARTIAL: 'Đã nộp một phần', UNPAID: 'Chưa nộp' };
  const badgeColors = {
    PAID: 'bg-status-paid-bg text-on-status-paid',
    PARTIAL: 'bg-status-partial-bg text-on-status-partial',
    UNPAID: 'bg-status-unpaid-bg text-on-status-unpaid'
  };
  let activeRequest;
  let lastCode = '';

  function hideResults() {
    byId('academic-card').hidden = true;
    byId('finance-stage').hidden = true;
    byId('state-banner').hidden = true;
    byId('empty').hidden = true;
  }

  function showError(title, message, canRetry, status = 'network') {
    const states = {
      400: ['400 · Mã không hợp lệ', 'error'],
      404: ['404 · Không tìm thấy', 'neutral'],
      502: ['502 · Lỗi dịch vụ nguồn', 'error'],
      504: ['504 · Quá thời gian chờ', 'warning'],
      timeout: ['Quá thời gian chờ kết nối', 'warning'],
      network: ['Lỗi kết nối hoặc phản hồi', 'neutral']
    };
    const [label, tone] = states[status] || [String(status) + ' · Lỗi hệ thống', 'error'];
    byId('error-status').textContent = label;
    byId('state-banner').dataset.tone = tone;
    byId('state-title').textContent = title;
    byId('state-msg').textContent = message;
    byId('retry').hidden = !canRetry;
    byId('state-banner').hidden = false;
  }

  function money(amount, currency) {
    return new Intl.NumberFormat('vi-VN', {
      style: 'currency', currency, maximumFractionDigits: 2
    }).format(amount);
  }

  function renderRecent() {
    byId('recent-list').replaceChildren();
    for (const [code, record] of [...recent].reverse()) {
      const button = document.createElement('button');
      button.type = 'button';
      button.dataset.code = code;
      button.className = 'recent-item flex items-center justify-between gap-3 px-3.5 py-2.5 rounded-lg bg-navy-card border border-navy-border text-left hover:bg-navy-deep transition-colors';
      const name = document.createElement('span');
      name.className = 'text-xs text-white';
      name.textContent = code + ' · ' + record.student.fullName;
      const amount = document.createElement('span');
      amount.className = 'text-xs text-white/70 shrink-0 tabular-nums';
      amount.textContent = money(record.tuition.outstandingAmount, record.tuition.currency);
      button.append(name, amount);
      byId('recent-list').append(button);
    }
  }

  function validSummary(data, code) {
    const student = data?.student;
    const tuition = data?.tuition;
    return student?.studentId === code && tuition?.studentId === code
      && ['fullName', 'email', 'major'].every(key => typeof student[key] === 'string')
      && Number.isFinite(tuition.outstandingAmount) && tuition.outstandingAmount >= 0
      && typeof tuition.currency === 'string' && /^[A-Z]{3}$/.test(tuition.currency)
      && Object.hasOwn(labels, tuition.status);
  }

  function render(data, code, response, elapsed) {
    const { student, tuition } = data;
    byId('student-id').textContent = student.studentId;
    byId('student-name').textContent = student.fullName;
    byId('student-initials').textContent = student.fullName.trim().split(/\s+/).slice(-2).map(word => word[0]).join('').toUpperCase();
    byId('student-email').textContent = student.email;
    byId('student-major').textContent = student.major;
    byId('amount').textContent = money(tuition.outstandingAmount, tuition.currency);
    byId('finance-id').textContent = tuition.studentId;
    byId('currency').textContent = tuition.currency;
    byId('status-badge').className = 'inline-flex items-center px-3.5 py-1 rounded-full border-2 border-navy text-xs font-bold ' + badgeColors[tuition.status];
    byId('status-badge').textContent = labels[tuition.status];
    byId('academic-endpoint').textContent = 'GET /api/academic/students/' + code;
    byId('finance-endpoint').textContent = 'GET /api/finance/tuition/' + code;
    byId('api-req').textContent = 'GET /api/portal/student-summary/' + code;
    byId('api-student-json').textContent = JSON.stringify(student, null, 2);
    byId('api-tuition-json').textContent = JSON.stringify(tuition, null, 2);
    byId('response-status').textContent = response.status + ' OK · application/json';
    byId('http-status').textContent = response.status + ' OK';
    byId('response-time').textContent = elapsed + ' ms';
    const correlationId = response.headers.get('X-Correlation-ID');
    byId('correlation').textContent = correlationId ? 'X-Correlation-ID · ' + correlationId : '';
    recent.delete(code);
    recent.set(code, data);
    if (recent.size > 4) recent.delete(recent.keys().next().value);
    renderRecent();
    byId('academic-card').hidden = false;
    byId('finance-stage').hidden = false;
  }

  async function lookup(raw) {
    activeRequest?.abort();
    const controller = new AbortController();
    activeRequest = controller;
    hideResults();
    const code = raw.trim();
    lastCode = code;
    byId('main').setAttribute('aria-busy', 'false');
    byId('submit').disabled = false;
    byId('btn-label').textContent = 'Tra cứu';
    input.setAttribute('aria-invalid', 'false');
    if (!/^[A-Za-z0-9_-]{1,20}$/.test(code)) {
      input.setAttribute('aria-invalid', 'true');
      byId('feedback').textContent = 'Mã sinh viên gồm 1–20 ký tự chữ, số, dấu gạch ngang hoặc gạch dưới.';
      byId('feedback').className = 'text-xs text-red-300';
      byId('empty').hidden = false;
      input.focus();
      return;
    }
    document.querySelectorAll('.quick-code').forEach(button => {
      const selected = button.dataset.code === code;
      button.setAttribute('aria-pressed', String(selected));
      button.classList.toggle('bg-primary', selected);
      button.classList.toggle('bg-navy-card', !selected);
    });
    byId('feedback').textContent = 'Đang lấy hồ sơ và công nợ từ Portal…';
    byId('feedback').className = 'text-xs text-white/75';
    byId('main').setAttribute('aria-busy', 'true');
    byId('submit').disabled = true;
    byId('btn-label').textContent = 'Đang tra cứu…';
    const started = performance.now();
    const timer = setTimeout(() => controller.abort('timeout'), 15000);
    try {
      const response = await fetch('/api/portal/student-summary/' + encodeURIComponent(code), {
        signal: controller.signal, headers: { Accept: 'application/json' }, cache: 'no-store'
      });
      if (activeRequest !== controller) return;
      if (!response.ok) {
        const errors = {
          400: ['Mã sinh viên không hợp lệ', 'Vui lòng kiểm tra lại mã sinh viên.', false],
          404: ['Không tìm thấy dữ liệu', 'Không tìm thấy hồ sơ hoặc học phí cho mã ' + code + '.', false],
          502: ['Dịch vụ nguồn gặp sự cố', 'Portal chưa lấy được dữ liệu từ Academic hoặc Finance. Vui lòng thử lại.', true],
          504: ['Dịch vụ phản hồi chậm', 'Dịch vụ nguồn phản hồi quá thời gian chờ. Vui lòng thử lại.', true]
        };
        showError(...(errors[response.status] || ['Tra cứu chưa thành công', 'Hệ thống gặp sự cố. Vui lòng thử lại.', true]), response.status);
        return;
      }
      const data = await response.json();
      if (activeRequest !== controller) return;
      if (!validSummary(data, code)) throw new Error('invalid-response');
      render(data, code, response, Math.round(performance.now() - started));
    } catch (error) {
      if (activeRequest !== controller) return;
      if (controller.signal.reason === 'timeout') {
        showError('Quá thời gian chờ', 'Portal chưa phản hồi sau 15 giây. Vui lòng thử lại.', true, 'timeout');
      } else {
        showError('Không thể lấy dữ liệu', error.message === 'invalid-response'
          ? 'Phản hồi Portal chưa đúng cấu trúc dữ liệu yêu cầu.'
          : 'Vui lòng kiểm tra kết nối và trạng thái hệ thống, sau đó thử lại.', true);
      }
    } finally {
      clearTimeout(timer);
      if (activeRequest === controller) {
        byId('submit').disabled = false;
        byId('btn-label').textContent = 'Tra cứu';
        byId('main').setAttribute('aria-busy', 'false');
        byId('feedback').textContent = 'Nhập mã sinh viên để xem hồ sơ và học phí.';
      }
    }
  }

  byId('form').addEventListener('submit', event => {
    event.preventDefault();
    lookup(input.value);
  });
  byId('retry').addEventListener('click', () => lookup(lastCode));
  document.addEventListener('click', event => {
    const button = event.target.closest('button[data-code]');
    if (!button) return;
    input.value = button.dataset.code;
    lookup(input.value);
  });
})();
