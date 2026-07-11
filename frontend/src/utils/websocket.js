class WebSocketClient {
    constructor() {
        this.ws = null
        this.reconnectTimer = null
        this.listeners = {}
        this.isConnected = false
    }

    connect() {
        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
        const host = import.meta.env.VITE_WS_URL || `ws://localhost:8080`
        const url = `${host}/ws/price`

        this.ws = new WebSocket(url)

        this.ws.onopen = () => {
            this.isConnected = true
            console.log('WebSocket 连接成功')
            this.trigger('connected')
        }

        this.ws.onmessage = (event) => {
            try {
                const data = JSON.parse(event.data)
                this.trigger('message', data)
            } catch (e) {
                console.error('解析消息失败:', e)
            }
        }

        this.ws.onclose = () => {
            this.isConnected = false
            console.log('WebSocket 连接断开，尝试重连...')
            this.reconnect()
        }

        this.ws.onerror = (error) => {
            console.error('WebSocket 错误:', error)
        }
    }

    reconnect() {
        if (this.reconnectTimer) return
        this.reconnectTimer = setTimeout(() => {
            this.reconnectTimer = null
            this.connect()
        }, 3000)
    }

    on(event, callback) {
        if (!this.listeners[event]) {
            this.listeners[event] = []
        }
        this.listeners[event].push(callback)
    }

    trigger(event, data) {
        const callbacks = this.listeners[event] || []
        callbacks.forEach(cb => cb(data))
    }

    off(event, callback) {
        if (!this.listeners[event]) return
        this.listeners[event] = this.listeners[event].filter(cb => cb !== callback)
    }

    send(data) {
        if (this.isConnected && this.ws) {
            this.ws.send(typeof data === 'string' ? data : JSON.stringify(data))
        }
    }

    disconnect() {
        if (this.reconnectTimer) {
            clearTimeout(this.reconnectTimer)
            this.reconnectTimer = null
        }
        if (this.ws) {
            this.ws.close()
        }
    }
}

// 单例
export const wsClient = new WebSocketClient()