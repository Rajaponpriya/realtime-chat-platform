import { useEffect, useRef, useState } from 'react'
import { Client } from '@stomp/stompjs'
import './App.css'

const WS_URL = 'ws://localhost:8080/ws'
const API_URL = 'http://localhost:8080'

const rooms = [
  { id: 1, name: 'Room 1' },
  { id: 2, name: 'Room 2' },
  { id: 3, name: 'Room 3' },
]

function App() {
  const [selectedRoomId, setSelectedRoomId] = useState(1)
  const [senderId, setSenderId] = useState(5)
  const [message, setMessage] = useState('')
  const [messages, setMessages] = useState([])
  const [connectionStatus, setConnectionStatus] = useState('Disconnected')

  const stompClientRef = useRef(null)
  const subscriptionRef = useRef(null)
  const messagesEndRef = useRef(null)

  const selectedRoom = rooms.find((room) => room.id === selectedRoomId)

  useEffect(() => {
    connect()

    return () => {
      disconnect()
    }
  }, [])

  useEffect(() => {
    if (connectionStatus === 'Connected') {
      subscribeToRoom(selectedRoomId)
      loadMessages(selectedRoomId)
    }
  }, [selectedRoomId, connectionStatus])

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({
      behavior: 'smooth',
    })
  }, [messages])

  function connect() {
    if (stompClientRef.current?.connected) {
      return
    }

    setConnectionStatus('Connecting...')

    const client = new Client({
      brokerURL: WS_URL,

      reconnectDelay: 5000,

      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,

      debug: (message) => {
        console.log('[STOMP]', message)
      },

      onConnect: () => {
        console.log('WebSocket connected')

        setConnectionStatus('Connected')

        subscribeToRoom(selectedRoomId)
        loadMessages(selectedRoomId)
      },

      onDisconnect: () => {
        console.log('WebSocket disconnected')

        setConnectionStatus('Disconnected')
      },

      onStompError: (frame) => {
        console.error('STOMP error:', frame)

        setConnectionStatus('Connection Error')
      },

      onWebSocketError: (error) => {
        console.error('WebSocket error:', error)

        setConnectionStatus('Connection Error')
      },
    })

    stompClientRef.current = client

    client.activate()
  }

  function disconnect() {
    if (subscriptionRef.current) {
      subscriptionRef.current.unsubscribe()
      subscriptionRef.current = null
    }

    if (stompClientRef.current) {
      stompClientRef.current.deactivate()
      stompClientRef.current = null
    }

    setConnectionStatus('Disconnected')
  }

  function subscribeToRoom(roomId) {
    const client = stompClientRef.current

    if (!client?.connected) {
      return
    }

    if (subscriptionRef.current) {
      subscriptionRef.current.unsubscribe()
      subscriptionRef.current = null
    }

    const destination = `/topic/rooms/${roomId}`

    console.log('Subscribing to:', destination)

    subscriptionRef.current = client.subscribe(
      destination,
      (stompMessage) => {
        try {
          const receivedMessage = JSON.parse(stompMessage.body)

          console.log('Message received:', receivedMessage)

          setMessages((previousMessages) => {
            const alreadyExists = previousMessages.some(
              (item) => item.id === receivedMessage.id,
            )

            if (alreadyExists) {
              return previousMessages
            }

            return [...previousMessages, receivedMessage]
          })
        } catch (error) {
          console.error('Failed to parse message:', error)
        }
      },
    )
  }

  async function loadMessages(roomId) {
    try {
      const response = await fetch(
        `${API_URL}/api/messages/room/${roomId}`,
      )

      if (!response.ok) {
        throw new Error(
          `Failed to load messages: ${response.status}`,
        )
      }

      const data = await response.json()

      setMessages(data)
    } catch (error) {
      console.error('Failed to load messages:', error)

      setMessages([])
    }
  }

  function selectRoom(roomId) {
    if (roomId === selectedRoomId) {
      return
    }

    setMessages([])
    setSelectedRoomId(roomId)
  }

  function sendMessage(event) {
    event.preventDefault()

    const trimmedMessage = message.trim()

    if (!trimmedMessage) {
      return
    }

    const client = stompClientRef.current

    if (!client?.connected) {
      console.error('WebSocket is not connected')
      return
    }

    const payload = {
      roomId: Number(selectedRoomId),
      senderId: Number(senderId),
      content: trimmedMessage,
    }

    console.log('Sending message:', payload)

    client.publish({
      destination: '/app/chat.send',
      body: JSON.stringify(payload),
    })

    setMessage('')
  }

  function handleSenderIdChange(event) {
    setSenderId(event.target.value)
  }

  return (
    <div className="chat-app">
      <aside className="sidebar">
        <div className="sidebar-header">
          <div>
            <h1>Chat</h1>
            <span className="subtitle">Realtime messaging</span>
          </div>

          <span
            className={`status-dot ${
              connectionStatus === 'Connected'
                ? 'connected'
                : 'disconnected'
            }`}
          />
        </div>

        <div className="connection-status">
          <span>Status</span>
          <strong>{connectionStatus}</strong>
        </div>

        <div className="rooms-section">
          <div className="section-title">
            <span>Rooms</span>
          </div>

          <div className="room-list">
            {rooms.map((room) => (
              <button
                key={room.id}
                type="button"
                className={`room-item ${
                  room.id === selectedRoomId ? 'active' : ''
                }`}
                onClick={() => selectRoom(room.id)}
              >
                <span className="room-avatar">
                  {room.name.charAt(room.name.length - 1)}
                </span>

                <span className="room-info">
                  <strong>{room.name}</strong>
                  <small>Room ID: {room.id}</small>
                </span>
              </button>
            ))}
          </div>
        </div>
      </aside>

      <main className="chat-panel">
        <header className="chat-header">
          <div>
            <h2>{selectedRoom?.name}</h2>
            <span>
              Room ID: {selectedRoomId}
            </span>
          </div>

          <div className="sender-control">
            <label htmlFor="senderId">
              Sender ID
            </label>

            <input
              id="senderId"
              type="number"
              value={senderId}
              onChange={handleSenderIdChange}
              min="1"
            />
          </div>
        </header>

        <section className="messages-container">
          {messages.length === 0 ? (
            <div className="empty-state">
              <div className="empty-icon">💬</div>

              <h3>No messages yet</h3>

              <p>
                Start a conversation in {selectedRoom?.name}.
              </p>
            </div>
          ) : (
            <div className="messages-list">
              {messages.map((item, index) => {
                const isOwnMessage =
                  Number(item.senderId) === Number(senderId)

                return (
                  <div
                    key={item.id ?? index}
                    className={`message-row ${
                      isOwnMessage ? 'own' : 'other'
                    }`}
                  >
                    <div className="message-bubble">
                      <div className="message-meta">
                        <strong>
                          User {item.senderId}
                        </strong>
                      </div>

                      <div className="message-content">
                        {item.content}
                      </div>
                    </div>
                  </div>
                )
              })}

              <div ref={messagesEndRef} />
            </div>
          )}
        </section>

        <form
          className="message-input-area"
          onSubmit={sendMessage}
        >
          <input
            type="text"
            value={message}
            onChange={(event) =>
              setMessage(event.target.value)
            }
            placeholder={`Message ${selectedRoom?.name}...`}
          />

          <button
            type="submit"
            disabled={
              !message.trim() ||
              connectionStatus !== 'Connected'
            }
          >
            Send
          </button>
        </form>
      </main>
    </div>
  )
}

export default App