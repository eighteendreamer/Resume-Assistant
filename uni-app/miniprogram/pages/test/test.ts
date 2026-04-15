// pages/test/test.ts
Page({
  data: {
    display: '0',
    prevValue: '',
    operator: '',
    shouldResetDisplay: false
  },

  onInput(e: any) {
    const value = e.currentTarget.dataset.value;
    const { display, shouldResetDisplay } = this.data;

    if (shouldResetDisplay) {
      this.setData({
        display: value,
        shouldResetDisplay: false
      });
    } else {
      this.setData({
        display: display === '0' ? value : display + value
      });
    }
  },

  onOperator(e: any) {
    const operator = e.currentTarget.dataset.value;
    this.setData({
      prevValue: this.data.display,
      operator: operator,
      shouldResetDisplay: true
    });
  },

  onEqual() {
    const { display, prevValue, operator } = this.data;
    const current = parseFloat(display);
    const previous = parseFloat(prevValue);
    let result = 0;

    switch (operator) {
      case '+':
        result = previous + current;
        break;
      case '-':
        result = previous - current;
        break;
      case '*':
        result = previous * current;
        break;
      case '/':
        if (current === 0) {
          wx.showToast({ title: '不能除以零', icon: 'none' });
          return;
        }
        result = previous / current;
        break;
      default:
        return;
    }

    this.setData({
      display: String(result),
      prevValue: '',
      operator: '',
      shouldResetDisplay: true
    });
  },

  onClear() {
    this.setData({
      display: '0',
      prevValue: '',
      operator: '',
      shouldResetDisplay: false
    });
  },

  onDelete() {
    const { display } = this.data;
    if (display.length > 1) {
      this.setData({
        display: display.slice(0, -1)
      });
    } else {
      this.setData({
        display: '0'
      });
    }
  },

  onDecimal() {
    const { display, shouldResetDisplay } = this.data;
    if (shouldResetDisplay) {
      this.setData({
        display: '0.',
        shouldResetDisplay: false
      });
    } else if (!display.includes('.')) {
      this.setData({
        display: display + '.'
      });
    }
  }
})
