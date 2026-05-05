export type BillStatus = 'PENDING' | 'PAID' | 'OVERDUE' | 'CANCELLED'
export type SubscriptionStatus = 'ACTIVE' | 'PAUSED' | 'CANCELLED'
export type CycleType = 'MONTHLY' | 'QUARTERLY' | 'HALF_YEARLY' | 'YEARLY' | 'CUSTOM_DAYS' | 'ONCE'

export interface ApiResponse<T> {
  code: string
  message: string
  data: T
}

export interface PageResponse<T> {
  pageNo: number
  pageSize: number
  total: number
  records: T[]
}

export interface UserProfile {
  id: number
  username: string
  nickname: string
  avatar?: string
}

export interface Category {
  id: number
  name: string
  icon: string
  color: string
  monthlyBudget?: number
  sortOrder: number
}

export interface PaymentMethod {
  id: number
  name: string
  type: string
  defaultMethod: boolean
  remark?: string
}

export interface Subscription {
  id: number
  name: string
  categoryId: number
  amount: number
  currency: string
  cycleType: CycleType
  nextBillingDate: string
  billingDay?: number
  paymentMethodId?: number
  autoRenew: boolean
  status: SubscriptionStatus
  remark?: string
  totalPaidAmount?: number
}

export interface Bill {
  id: number
  subscriptionId?: number
  billName: string
  billType: string
  amount: number
  currency: string
  dueDate: string
  paidDate?: string
  paymentMethodId?: number
  status: BillStatus
  remark?: string
}

export interface Dashboard {
  monthlyExpected: number
  monthlyPaid: number
  pendingBillCount: number
  upcomingSubscriptionCount: number
  monthlyBudget: number
  budgetUsageRate: number
  upcomingSubscriptions: Subscription[]
  recentBills: Bill[]
}

export interface SubscriptionMonthlyCostItem {
  subscriptionId: number
  name: string
  categoryId: number
  amount: number
  cycleType: CycleType
  monthlyAmount: number
  nextBillingDate: string
}

export interface SubscriptionMonthlyCost {
  monthlyTotal: number
  annualTotal: number
  subscriptionCount: number
  items: SubscriptionMonthlyCostItem[]
}
