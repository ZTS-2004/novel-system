import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'
import Recharge from '@/views/Recharge.vue'

vi.mock('@/utils/request')
vi.mock('element-plus', async () => {
  const actual = await vi.importActual('element-plus')
  return {
    ...actual,
    ElMessage: {
      success: vi.fn(),
      error: vi.fn(),
      warning: vi.fn()
    },
    ElMessageBox: {
      confirm: vi.fn(),
      alert: vi.fn()
    }
  }
})

describe('Recharge.vue - 充值/支付流程组件', () => {
  let wrapper
  let userStore

  const createWrapper = () => {
    return mount(Recharge, {
      global: {
        stubs: {
          'el-icon': true,
          'el-input': {
            template: '<input :value="modelValue" @input="$emit(\'update:modelValue\', $event.target.value)" />',
            props: ['modelValue', 'placeholder', 'type', 'min'],
            emits: ['update:modelValue']
          },
          'el-button': {
            template: '<button :disabled="disabled" :loading="loading" @click="$emit(\'click\')"><slot /></button>',
            props: ['type', 'size', 'disabled', 'loading', 'text'],
            emits: ['click']
          },
          'el-empty': {
            template: '<div class="el-empty"><slot /></div>',
            props: ['description']
          },
          'el-tag': {
            template: '<span><slot /></span>',
            props: ['type', 'size', 'effect', 'round']
          },
          'el-dialog': {
            template: '<div v-if="modelValue"><slot /><slot name="footer" /></div>',
            props: ['modelValue', 'title', 'width', 'closeOnClickModal', 'showClose']
          },
          'app-logo': true,
          'notification-bell': true
        },
        mocks: {
          $router: {
            push: vi.fn()
          }
        }
      }
    })
  }

  beforeEach(() => {
    vi.clearAllMocks()
    request.mockReset()

    request.mockResolvedValueOnce({
      code: 200,
      data: { totalBalance: 100, rechargeBalance: 80, giftBalance: 20 }
    })
    request.mockResolvedValueOnce({
      code: 200,
      data: { records: [], total: 0 }
    })
  })

  describe('组件渲染正确性', () => {
    it('应渲染充值页面容器', async () => {
      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.recharge-container').exists()).toBe(true)
    })

    it('应显示余额信息', async () => {
      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.balance-section').exists()).toBe(true)
      expect(wrapper.find('.balance-value').exists()).toBe(true)
    })

    it('应显示充值套餐列表', async () => {
      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.package-section').exists()).toBe(true)
      const packages = wrapper.findAll('.package-card')
      expect(packages.length).toBe(6)
    })

    it('应显示支付方式选择', async () => {
      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.payment-section').exists()).toBe(true)
      const options = wrapper.findAll('.payment-option')
      expect(options.length).toBe(2)
    })

    it('应显示充值按钮', async () => {
      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.recharge-submit-btn').exists()).toBe(true)
    })

    it('应显示充值记录区域', async () => {
      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.history-section').exists()).toBe(true)
    })
  })

  describe('套餐选择交互', () => {
    it('默认应选中推荐套餐', async () => {
      wrapper = createWrapper()
      await flushPromises()

      const selectedPkg = wrapper.find('.package-card.selected')
      expect(selectedPkg.exists()).toBe(true)
    })

    it('点击套餐应切换选中状态', async () => {
      wrapper = createWrapper()
      await flushPromises()

      const packages = wrapper.findAll('.package-card')
      await packages[0].trigger('click')

      expect(wrapper.vm.selectedPackage).toBe(60)
    })

    it('选择套餐后应清空自定义金额', async () => {
      wrapper = createWrapper()
      await flushPromises()

      wrapper.vm.customAmount = '15'
      await wrapper.vm.$nextTick()

      const packages = wrapper.findAll('.package-card')
      await packages[0].trigger('click')

      expect(wrapper.vm.customAmount).toBe('')
    })

    it('推荐套餐应显示推荐标签', async () => {
      wrapper = createWrapper()
      await flushPromises()

      const recommended = wrapper.findAll('.package-card.recommended')
      expect(recommended.length).toBeGreaterThan(0)
    })

    it('有赠送的套餐应显示赠送信息', async () => {
      wrapper = createWrapper()
      await flushPromises()

      const bonusTags = wrapper.findAll('.package-bonus')
      expect(bonusTags.length).toBeGreaterThan(0)
    })
  })

  describe('自定义金额', () => {
    it('输入自定义金额应取消套餐选择', async () => {
      wrapper = createWrapper()
      await flushPromises()

      wrapper.vm.handleCustomInput('10')
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.selectedPackage).toBe(0)
    })

    it('自定义金额低于6元应提示', async () => {
      wrapper = createWrapper()
      await flushPromises()

      wrapper.vm.handleCustomInput('5')
      await wrapper.vm.$nextTick()

      expect(ElMessage.warning).toHaveBeenCalledWith('最低充值金额为6元')
    })

    it('自定义金额应正确计算书币', async () => {
      wrapper = createWrapper()
      await flushPromises()

      wrapper.vm.customAmount = '10'
      wrapper.vm.selectedPackage = 0
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.currentCoins).toBe(100)
    })
  })

  describe('支付方式选择', () => {
    it('默认应选中支付宝', async () => {
      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.vm.paymentMethod).toBe('alipay')
    })

    it('点击微信支付应切换支付方式', async () => {
      wrapper = createWrapper()
      await flushPromises()

      const wechatOption = wrapper.findAll('.payment-option')[1]
      await wechatOption.trigger('click')

      expect(wrapper.vm.paymentMethod).toBe('wechat')
    })
  })

  describe('充值流程 - 异步请求mock', () => {
    it('充值成功应显示成功弹窗', async () => {
      ElMessageBox.confirm.mockResolvedValueOnce('confirm')

      request.mockResolvedValueOnce({
        code: 200,
        data: { orderId: 1, status: 1 }
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { totalBalance: 200, rechargeBalance: 180, giftBalance: 20 }
      })
      request.mockResolvedValueOnce({
        code: 200,
        data: { records: [], total: 0 }
      })

      wrapper = createWrapper()
      await flushPromises()

      await wrapper.vm.handleRecharge()
      await flushPromises()

      expect(request).toHaveBeenCalledWith(
        expect.objectContaining({
          method: 'POST',
          url: '/users/me/wallet/recharge'
        })
      )
      expect(wrapper.vm.showResultDialog).toBe(true)
      expect(wrapper.vm.rechargeResult.success).toBe(true)
    })

    it('用户取消充值确认应不执行充值', async () => {
      ElMessageBox.confirm.mockRejectedValueOnce('cancel')

      wrapper = createWrapper()
      await flushPromises()

      await wrapper.vm.handleRecharge()
      await flushPromises()

      expect(wrapper.vm.recharging).toBe(false)
    })

    it('充值失败应显示失败弹窗', async () => {
      ElMessageBox.confirm.mockResolvedValueOnce('confirm')

      request.mockRejectedValueOnce(new Error('充值失败'))

      wrapper = createWrapper()
      await flushPromises()

      await wrapper.vm.handleRecharge()
      await flushPromises()

      expect(wrapper.vm.showResultDialog).toBe(true)
      expect(wrapper.vm.rechargeResult.success).toBe(false)
    })
  })

  describe('余额加载', () => {
    it('应正确加载并显示余额', async () => {
      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.vm.balance).toBe(100)
    })

    it('应显示余额明细', async () => {
      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.vm.balanceDetail).toEqual({
        rechargeBalance: 80,
        giftBalance: 20
      })
    })
  })

  describe('充值记录', () => {
    it('应加载充值记录', async () => {
      wrapper = createWrapper()
      await flushPromises()

      expect(request).toHaveBeenCalledWith(
        expect.objectContaining({
          method: 'GET',
          url: '/users/me/wallet/recharges'
        })
      )
    })

    it('无充值记录应显示空状态', async () => {
      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.empty-state').exists() || wrapper.find('.el-empty').exists()).toBe(true)
    })
  })

  describe('订单摘要', () => {
    it('应显示当前订单金额和书币数', async () => {
      wrapper = createWrapper()
      await flushPromises()

      expect(wrapper.find('.order-summary').exists()).toBe(true)
      expect(wrapper.find('.summary-price').exists()).toBe(true)
      expect(wrapper.find('.summary-coins').exists()).toBe(true)
    })
  })

  describe('充值结果弹窗', () => {
    it('成功弹窗应显示充值详情', async () => {
      wrapper = createWrapper()
      await flushPromises()

      wrapper.vm.rechargeResult = {
        success: true,
        price: 10,
        coins: 100,
        bonus: 0,
        newBalance: 200,
        message: ''
      }
      wrapper.vm.showResultDialog = true
      await wrapper.vm.$nextTick()

      expect(wrapper.find('.result-dialog').exists() || wrapper.find('.result-content').exists()).toBe(true)
    })
  })
})
