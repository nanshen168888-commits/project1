import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useTransactionStore = defineStore('transaction', () => {
    const records = ref([
        {
            id: 1,
            type: 'recharge',
            amount: 1000,
            coin: 'USDT',
            orderNo: 'DEP20260711001',
            status: 'success',
            time: '2026-07-11 14:30:00'
        },
        {
            id: 2,
            type: 'withdraw',
            amount: -500,
            coin: 'USDT',
            orderNo: 'WIT20260711002',
            status: 'pending',
            time: '2026-07-11 13:20:00'
        },
        {
            id: 3,
            type: 'recharge',
            amount: 2000,
            coin: 'USDT',
            orderNo: 'DEP20260710003',
            status: 'failed',
            time: '2026-07-10 16:45:00'
        },
        {
            id: 4,
            type: 'withdraw',
            amount: -300,
            coin: 'USDT',
            orderNo: 'WIT20260709004',
            status: 'success',
            time: '2026-07-09 10:15:00'
        }
    ])

    let idCounter = 5

    function addRechargeRecord(amount, coin, orderNo, status = 'success') {
        records.value.unshift({
            id: idCounter++,
            type: 'recharge',
            amount: amount,
            coin: coin,
            orderNo: orderNo || `DEP${Date.now()}`,
            status: status,
            time: new Date().toLocaleString('zh-CN', {
                year: 'numeric',
                month: '2-digit',
                day: '2-digit',
                hour: '2-digit',
                minute: '2-digit',
                second: '2-digit'
            }).replace(/\//g, '-')
        })
    }

    function addWithdrawRecord(amount, coin, address, orderNo, status = 'success') {
        records.value.unshift({
            id: idCounter++,
            type: 'withdraw',
            amount: -amount,
            coin: coin,
            address: address,
            orderNo: orderNo || `WIT${Date.now()}`,
            status: status,
            time: new Date().toLocaleString('zh-CN', {
                year: 'numeric',
                month: '2-digit',
                day: '2-digit',
                hour: '2-digit',
                minute: '2-digit',
                second: '2-digit'
            }).replace(/\//g, '-')
        })
    }

    function getRecords() {
        return records.value
    }

    return {
        records,
        addRechargeRecord,
        addWithdrawRecord,
        getRecords
    }
})