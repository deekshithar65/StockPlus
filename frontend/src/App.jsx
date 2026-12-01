import React, { useState, useEffect } from 'react'
import axios from 'axios'
import './App.css'

function App() {
  const [products, setProducts] = useState([])
  const [pricingSuggestions, setPricingSuggestions] = useState([])
  const [reorderSuggestions, setReorderSuggestions] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  // Fetch all data
  const fetchData = async () => {
    setLoading(true)
    setError(null)
    try {
      const [productsRes, pricingRes, reorderRes] = await Promise.all([
        axios.get('/api/products'),
        axios.get('/api/pricing-suggestions/pending'),
        axios.get('/api/reorder-suggestions/pending')
      ])
      setProducts(productsRes.data)
      setPricingSuggestions(pricingRes.data)
      setReorderSuggestions(reorderRes.data)
    } catch (err) {
      setError('Failed to fetch data')
      console.error(err)
    } finally {
      setLoading(false)
    }
  }

  // Simulate sale
  const simulateSale = async (productId) => {
    try {
      await axios.post(`/api/products/${productId}/orders`)
      fetchData() // Refresh data
    } catch (err) {
      setError('Failed to simulate sale')
      console.error(err)
    }
  }

  // Accept pricing suggestion
  const acceptPricingSuggestion = async (suggestionId) => {
    try {
      await axios.patch(`/api/pricing-suggestions/${suggestionId}`, { status: 'ACCEPTED' })
      fetchData() // Refresh data
    } catch (err) {
      setError('Failed to accept pricing suggestion')
      console.error(err)
    }
  }

  // Reject pricing suggestion
  const rejectPricingSuggestion = async (suggestionId) => {
    try {
      await axios.patch(`/api/pricing-suggestions/${suggestionId}`, { status: 'REJECTED' })
      fetchData() // Refresh data
    } catch (err) {
      setError('Failed to reject pricing suggestion')
      console.error(err)
    }
  }

  // Accept reorder suggestion
  const acceptReorderSuggestion = async (suggestionId) => {
    try {
      await axios.patch(`/api/reorder-suggestions/${suggestionId}`, { status: 'ACCEPTED' })
      fetchData() // Refresh data
    } catch (err) {
      setError('Failed to accept reorder suggestion')
      console.error(err)
    }
  }

  // Reject reorder suggestion
  const rejectReorderSuggestion = async (suggestionId) => {
    try {
      await axios.patch(`/api/reorder-suggestions/${suggestionId}`, { status: 'REJECTED' })
      fetchData() // Refresh data
    } catch (err) {
      setError('Failed to reject reorder suggestion')
      console.error(err)
    }
  }

  useEffect(() => {
    fetchData()
  }, [])

  if (loading) return <div className="loading">Loading...</div>
  if (error) return <div className="error">Error: {error}</div>

  return (
    <div className="app">
      <header className="app-header">
        <h1>StockPulse - AI Inventory & Dynamic Pricing Engine</h1>
        <button onClick={fetchData} className="refresh-btn">Refresh Data</button>
      </header>

      {/* Products Table */}
      <section className="products-section">
        <h2>Product Inventory</h2>
        <table className="products-table">
          <thead>
            <tr>
              <th>Product</th>
              <th>SKU</th>
              <th>Stock</th>
              <th>Price</th>
              <th>Demand</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {products.map(product => (
              <tr key={product.id}>
                <td>{product.name}</td>
                <td>{product.sku}</td>
                <td>
                  {product.stockLevel}
                  {product.stockLevel < product.reorderThreshold && (
                    <span className="badge inventory-low">LOW STOCK</span>
                  )}
                </td>
                <td>₹{product.currentPrice}</td>
                <td>{product.demandVelocity}</td>
                <td>{product.status}</td>
                <td>
                  <button 
                    onClick={() => simulateSale(product.id)}
                    className="btn-secondary"
                  >
                    Simulate Sale
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
      {/* Reorder Suggestions */}
      <section className="suggestions-section">
        <h2>Reorder Suggestions</h2>
        {reorderSuggestions.length === 0 ? (
          <p>No pending reorder suggestions</p>
        ) : (
          <div className="suggestions-grid">
            {reorderSuggestions.map(suggestion => (
              <div key={suggestion.id} className="suggestion-card">
                <div className="suggestion-header">
                  <h3>{suggestion.product?.name}</h3>
                  <span className={`badge trigger-${suggestion.triggerReason.toLowerCase()}`}>
                    {suggestion.triggerReason.replace('_', ' ')}
                  </span>
                </div>
                <div className="suggestion-details">
                  <p><strong>Current Stock:</strong> {suggestion.currentStock}</p>
                  <p><strong>Recommended Quantity:</strong> {suggestion.recommendedQuantity}</p>
                  <p><strong>Lead Time:</strong> {suggestion.suggestedLeadTimeDays || 'N/A'} days</p>
                  <p><strong>Confidence:</strong> {(suggestion.confidence * 100).toFixed(0)}%</p>
                  <p><strong>Reasoning:</strong> {suggestion.reasoning}</p>
                </div>
                <div className="suggestion-actions">
                  <button 
                    onClick={() => acceptReorderSuggestion(suggestion.id)}
                    className="btn-primary"
                  >
                    Accept
                  </button>
                  <button 
                    onClick={() => rejectReorderSuggestion(suggestion.id)}
                    className="btn-danger"
                  >
                    Reject
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  )
}

export default App