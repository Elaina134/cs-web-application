<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getWallet, getWalletLedger, setPayPassword } from '../api/wallet'
import { formatAmount, formatPrice } from '../utils/format'

const wallet = ref(null)
const ledger = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)

const payDialogVisible = ref(false)
const payFormRef = ref()
const payLoading = ref(false)
const payForm = reactive({
  oldPayPassword: '',
  newPayPassword: '',
  confirmPayPassword: ''
})

const hasPayPassword = computed(() => Boolean(wallet.value?.payPasswordSet))

const typeLabels = {
  INIT_GRANT: '注册赠送',
  PAYMENT: '支付',
  REFUND: '退款',
  ADMIN_ADJUST: '管理员调整'
}

async function loadWallet() {
  try {
    wallet.value = await getWallet()
  } catch (err) {
    ElMessage.error(err.message || '钱包加载失败')
  }
}

async function loadLedger() {
  loading.value = true
  try {
    const data = await getWalletLedger({ page: page.value, size: size.value })
    ledger.value = data?.list || []
    total.value = data?.total || 0
  } catch (err) {
    ElMessage.error(err.message || '钱包流水加载失败')
  } finally {
    loading.value = false
  }
}

function handlePageChange() {
  loadLedger()
}

function typeLabel(type) {
  return typeLabels[type] || type
}

function validatePayPasswordConfirm(rule, value, callback) {
  if (value !== payForm.newPayPassword) {
    callback(new Error('两次输入的支付密码不一致'))
  } else {
    callback()
  }
}

const payPasswordRules = {
  oldPayPassword: [
    {
      validator: (rule, value, callback) => {
        if (hasPayPassword.value && !value) {
          callback(new Error('请输入原支付密码'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  newPayPassword: [
    { required: true, message: '请输入支付密码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '支付密码必须是 6 位数字', trigger: 'blur' }
  ],
  confirmPayPassword: [
    { required: true, message: '请再次输入支付密码', trigger: 'blur' },
    { validator: validatePayPasswordConfirm, trigger: ['blur', 'change'] }
  ]
}

function openPayDialog() {
  payForm.oldPayPassword = ''
  payForm.newPayPassword = ''
  payForm.confirmPayPassword = ''
  payDialogVisible.value = true
}

async function savePayPassword() {
  if (!payFormRef.value) return
  const valid = await payFormRef.value.validate().catch(() => false)
  if (!valid) return

  payLoading.value = true
  try {
    await setPayPassword({
      oldPayPassword: hasPayPassword.value ? payForm.oldPayPassword : undefined,
      newPayPassword: payForm.newPayPassword,
      confirmPayPassword: payForm.confirmPayPassword
    })
    payDialogVisible.value = false
    ElMessage.success(hasPayPassword.value ? '支付密码已修改' : '支付密码已设置')
    await loadWallet()
  } catch (err) {
    ElMessage.error(err.message || '支付密码设置失败')
  } finally {
    payLoading.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadWallet(), loadLedger()])
})
</script>

<template>
  <div class="wallet-page">
    <el-card shadow="never" class="balance-card">
      <template #header>
        <div class="card-title">我的钱包</div>
      </template>
      <div class="balance-value">¥{{ formatPrice(wallet?.balance) }}</div>
      <div class="pay-password-row">
        <el-tag :type="hasPayPassword ? 'success' : 'info'">
          {{ hasPayPassword ? '支付密码已设置' : '支付密码未设置' }}
        </el-tag>
        <el-button type="primary" plain @click="openPayDialog">
          {{ hasPayPassword ? '修改支付密码' : '设置支付密码' }}
        </el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="ledger-card">
      <template #header>
        <div class="card-title">钱包流水</div>
      </template>

      <el-table v-loading="loading" :data="ledger" stripe>
        <el-table-column label="时间" prop="createdAt" width="180" />
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="row.type === 'INIT_GRANT' ? 'success' : 'info'">
              {{ typeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="150">
          <template #default="{ row }">
            <span :class="Number(row.amount) >= 0 ? 'amount-positive' : 'amount-negative'">
              {{ formatAmount(row.amount) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="余额" width="150">
          <template #default="{ row }">
            ¥{{ formatPrice(row.balanceAfter) }}
          </template>
        </el-table-column>
        <el-table-column label="备注" prop="remark" min-width="180" />
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          background
          @current-change="handlePageChange"
          @size-change="handlePageChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="payDialogVisible"
      :title="hasPayPassword ? '修改支付密码' : '设置支付密码'"
      width="460px"
      destroy-on-close
    >
      <el-alert
        type="info"
        :closable="false"
        show-icon
        title="支付密码为 6 位数字，用于星槎钱包支付确认；请勿使用登录密码或简单排列。"
        class="dialog-tip"
      />
      <el-form
        ref="payFormRef"
        :model="payForm"
        :rules="payPasswordRules"
        label-position="top"
        @submit.prevent="savePayPassword"
      >
        <el-form-item v-if="hasPayPassword" label="原支付密码" prop="oldPayPassword">
          <el-input
            v-model="payForm.oldPayPassword"
            type="password"
            maxlength="6"
            show-password
            placeholder="请输入原支付密码"
          />
        </el-form-item>
        <el-form-item label="新支付密码" prop="newPayPassword">
          <el-input
            v-model="payForm.newPayPassword"
            type="password"
            maxlength="6"
            show-password
            placeholder="6 位数字"
          />
        </el-form-item>
        <el-form-item label="确认支付密码" prop="confirmPayPassword">
          <el-input
            v-model="payForm.confirmPayPassword"
            type="password"
            maxlength="6"
            show-password
            placeholder="请再次输入 6 位支付密码"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="payDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="payLoading" @click="savePayPassword">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.wallet-page {
  max-width: 1000px;
  margin: 0 auto;
}

.balance-card,
.ledger-card {
  margin-bottom: 18px;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #111827;
}

.balance-value {
  color: #dc2626;
  font-size: 40px;
  font-weight: 700;
  margin-bottom: 6px;
}

.balance-note {
  margin-bottom: 16px;
  color: #6b7280;
  font-size: 13px;
}

.pay-password-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.dialog-tip {
  margin-bottom: 16px;
}

.amount-positive {
  color: #059669;
  font-weight: 600;
}

.amount-negative {
  color: #dc2626;
  font-weight: 600;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
