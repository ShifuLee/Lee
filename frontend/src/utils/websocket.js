class WebSocketClient {
  constructor() {
    this.socket = null
    this.onMessage = null
    this.onClose = null
    this.reconnectDelay = 1000
    this.maxReconnectDelay = 5000
  }

  connect(userId) {
    const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws'
    const url = `${protocol}://${window.location.host}/ws/chat?userId=${userId}`
    
    this.socket = new WebSocket(url)
    
    this.socket.onopen = () => {
      this.send({ type: 'login', userId })
      this.reconnectDelay = 1000
    }
    
    this.socket.onmessage = (event) => {
      const message = JSON.parse(event.data)
      if (this.onMessage) {
        this.onMessage(message)
      }
    }
    
    this.socket.onclose = () => {
      if (this.onClose) {
        this.onClose()
      }
      this.scheduleReconnect(userId)
    }
    
    this.socket.onerror = () => {
      this.socket.close()
    }
  }

  send(message) {
    if (this.socket && this.socket.readyState === WebSocket.OPEN) {
      this.socket.send(JSON.stringify(message))
    }
  }

  scheduleReconnect(userId) {
    setTimeout(() => {
      this.connect(userId)
    }, this.reconnectDelay)
    
    this.reconnectDelay = Math.min(this.reconnectDelay * 2, this.maxReconnectDelay)
  }

  close() {
    if (this.socket) {
      this.socket.close()
      this.socket = null
    }
  }

  sendGroupMessage(userId, content) {
    this.send({ type: 'group', userId, content })
  }

  sendPrivateMessage(userId, toUserId, content) {
    this.send({ type: 'private', userId, toUserId, content })
  }

  logout(userId) {
    this.send({ type: 'logout', userId })
    this.close()
  }
}

export default WebSocketClient
