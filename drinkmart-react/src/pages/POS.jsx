import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import posApi from '../services/posApi';

const API_BASE = 'http://localhost:8080';

const getImageUrl = (url) => {
  if (!url) return '';
  if (url.startsWith('http')) return url;
  return `${API_BASE}${url.startsWith('/') ? '' : '/'}${url}`;
};

const POS = () => {
  const navigate = useNavigate();
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState('all');
  const [searchTerm, setSearchTerm] = useState('');
  const [cart, setCart] = useState([]);
  const [customerName, setCustomerName] = useState('');
  const [notes, setNotes] = useState('');
  const [paymentMethod, setPaymentMethod] = useState('CASH');
  
  // Loading & Modals
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [receipt, setReceipt] = useState(null);
  const [showLogsModal, setShowLogsModal] = useState(false);
  const [auditLogs, setAuditLogs] = useState([]);
  const [loadingLogs, setLoadingLogs] = useState(false);

  useEffect(() => {
    const user = JSON.parse(localStorage.getItem('drinkmart_user'));
    if (!user || !user.roles.includes('ROLE_ADMIN')) {
      navigate('/login');
      return;
    }
    fetchInitialData();
  }, [navigate]);

  const fetchInitialData = async () => {
    try {
      const [prodRes, catRes] = await Promise.all([
        api.get('/products'),
        api.get('/categories')
      ]);
      setProducts(prodRes.data.content || prodRes.data);
      setCategories(catRes.data);
    } catch (error) {
      console.error('POS data fetch failed', error);
    } finally {
      setLoading(false);
    }
  };

  const fetchAuditLogs = async () => {
    setLoadingLogs(true);
    try {
      const response = await posApi.getAuditLogs();
      setAuditLogs(response.data);
    } catch (error) {
      console.error('Failed to fetch audit logs', error);
      alert('Error fetching audit logs.');
    } finally {
      setLoadingLogs(false);
    }
  };

  const handleOpenLogs = () => {
    setShowLogsModal(true);
    fetchAuditLogs();
  };

  // Add Item to POS Cart
  const addToCart = (product) => {
    if (product.stock <= 0) return; // Out of stock

    const existingIndex = cart.findIndex(item => item.product.id === product.id);
    if (existingIndex > -1) {
      const currentQty = cart[existingIndex].quantity;
      if (currentQty >= product.stock) {
        alert(`Cannot add more. Only ${product.stock} units are available in stock.`);
        return;
      }
      const newCart = [...cart];
      newCart[existingIndex].quantity += 1;
      setCart(newCart);
    } else {
      setCart([...cart, { product, quantity: 1 }]);
    }
  };

  // Update Cart Quantity
  const updateQuantity = (productId, change) => {
    const index = cart.findIndex(item => item.product.id === productId);
    if (index === -1) return;

    const newCart = [...cart];
    const newQty = newCart[index].quantity + change;
    const availableStock = newCart[index].product.stock;

    if (newQty <= 0) {
      newCart.splice(index, 1);
    } else if (newQty > availableStock) {
      alert(`Cannot add more. Only ${availableStock} units are available in stock.`);
      return;
    } else {
      newCart[index].quantity = newQty;
    }
    setCart(newCart);
  };

  // Remove Item
  const removeFromCart = (productId) => {
    setCart(cart.filter(item => item.product.id !== productId));
  };

  // Clear Cart
  const clearCart = () => {
    setCart([]);
    setCustomerName('');
    setNotes('');
    setPaymentMethod('CASH');
  };

  // Calculations
  const subtotal = cart.reduce((sum, item) => {
    return sum + (item.product.price * item.quantity);
  }, 0);

  const totalDiscount = cart.reduce((sum, item) => {
    const discPercent = item.product.discountPercentage || 0;
    const itemTotal = item.product.price * item.quantity;
    return sum + (itemTotal * (discPercent / 100));
  }, 0);

  const grandTotal = subtotal - totalDiscount;

  // Handle POS Checkout Submit
  const handleCheckout = async () => {
    if (cart.length === 0) return;
    setSubmitting(true);
    try {
      const itemsPayload = cart.map(item => ({
        productId: item.product.id,
        quantity: item.quantity
      }));

      const payload = {
        items: itemsPayload,
        paymentMethod,
        customerName,
        notes
      };

      const response = await posApi.createPosSale(payload);
      setReceipt(response.data);
      clearCart();
      // Reload products to get latest stock levels
      fetchInitialData();
    } catch (error) {
      console.error('POS Checkout failed', error);
      alert('Checkout failed: ' + (error.message || 'Check stock levels and try again.'));
    } finally {
      setSubmitting(false);
    }
  };

  const handlePrint = () => {
    window.print();
  };

  // Client Side Filtering
  const filteredProducts = products.filter(p => {
    const matchesCategory = selectedCategory === 'all' || p.categoryId === Number(selectedCategory);
    const matchesSearch = p.productName.toLowerCase().includes(searchTerm.toLowerCase()) || 
                          (p.brand && p.brand.toLowerCase().includes(searchTerm.toLowerCase()));
    return matchesCategory && matchesSearch;
  });

  if (loading) return <div style={{padding:'100px', textAlign:'center'}}><i className="fas fa-spinner fa-spin fa-3x"></i></div>;

  return (
    <div className="pos-layout">
      {/* LEFT: Product Grid & Search */}
      <div className="pos-main">
        <div className="pos-header-controls">
          <div className="pos-search-row">
            <input 
              type="text" 
              className="pos-search-input" 
              placeholder="Search products by name or brand..." 
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
            />
            <button className="pos-logs-btn" onClick={handleOpenLogs}>
              <i className="fas fa-history"></i> Stock Audit Logs
            </button>
          </div>
          
          <div className="pos-categories-scroll">
            <button 
              className={`pos-category-chip ${selectedCategory === 'all' ? 'active' : ''}`}
              onClick={() => setSelectedCategory('all')}
            >
              All Products
            </button>
            {categories.map(cat => (
              <button 
                key={cat.id}
                className={`pos-category-chip ${selectedCategory === String(cat.id) ? 'active' : ''}`}
                onClick={() => setSelectedCategory(String(cat.id))}
              >
                {cat.categoryName}
              </button>
            ))}
          </div>
        </div>

        <div className="pos-product-grid">
          {filteredProducts.map(prod => {
            const isOutOfStock = prod.stock <= 0;
            const isLowStock = prod.stock > 0 && prod.stock <= 10;
            
            return (
              <div 
                key={prod.id} 
                className={`pos-prod-card ${isOutOfStock ? 'out-of-stock' : ''}`}
                onClick={() => !isOutOfStock && addToCart(prod)}
              >
                {/* Stock badge */}
                {isOutOfStock ? (
                  <span className="pos-prod-badge out-of-stock">Out of Stock</span>
                ) : isLowStock ? (
                  <span className="pos-prod-badge low-stock">Low Stock: {prod.stock}</span>
                ) : (
                  <span className="pos-prod-badge in-stock">In Stock: {prod.stock}</span>
                )}

                <div className="pos-prod-img-wrapper">
                  {prod.imageUrl ? (
                    <img 
                      src={getImageUrl(prod.imageUrl)} 
                      alt={prod.productName} 
                      className="pos-prod-img" 
                      onError={(e) => { e.target.src = ''; e.target.onerror = null; }}
                    />
                  ) : (
                    <span className="pos-prod-placeholder">🥤</span>
                  )}
                </div>

                <div className="pos-prod-name">{prod.productName}</div>
                <div className="pos-prod-brand">{prod.brand || 'DrinkMart'}</div>

                <div className="pos-prod-pricing">
                  <div>
                    <span className="pos-prod-price">₹{prod.discountedPrice || prod.price}</span>
                    {prod.discountPercentage > 0 && (
                      <span className="pos-prod-original-price">₹{prod.price}</span>
                    )}
                  </div>
                  <span className="pos-prod-volume">{prod.volume || 'N/A'}</span>
                </div>
              </div>
            );
          })}
        </div>
      </div>

      {/* RIGHT: Checkout Cart Sidebar */}
      <div className="pos-sidebar">
        <div className="pos-sidebar-header">
          <div className="pos-sidebar-title">
            <span>🛒 Active Cart</span>
            <span className="pos-cart-count">{cart.reduce((s,i) => s+i.quantity, 0)}</span>
          </div>
          {cart.length > 0 && (
            <button className="pos-clear-cart-btn" onClick={clearCart}>
              Clear
            </button>
          )}
        </div>

        {/* Cart Items */}
        <div className="pos-cart-items">
          {cart.length === 0 ? (
            <div className="pos-empty-cart">
              <i className="fas fa-shopping-basket"></i>
              <span>Cart is empty. Select products.</span>
            </div>
          ) : (
            cart.map(item => (
              <div key={item.product.id} className="pos-cart-item">
                <div className="pos-cart-item-info">
                  <span className="pos-cart-item-title">{item.product.productName}</span>
                  <span className="pos-cart-item-price">₹{(item.product.price * item.quantity).toFixed(2)}</span>
                </div>
                <div className="pos-cart-item-controls">
                  <div className="pos-qty-actions">
                    <button className="pos-qty-btn" onClick={() => updateQuantity(item.product.id, -1)}>-</button>
                    <span className="pos-qty-text">{item.quantity}</span>
                    <button className="pos-qty-btn" onClick={() => updateQuantity(item.product.id, 1)}>+</button>
                  </div>
                  <button className="pos-cart-item-remove" onClick={() => removeFromCart(item.product.id)}>
                    <i className="fas fa-trash"></i> Remove
                  </button>
                </div>
              </div>
            ))
          )}
        </div>

        {/* Customer Details Form */}
        <div className="pos-customer-form">
          <div className="pos-input-group">
            <label>Customer Name</label>
            <input 
              type="text" 
              className="pos-input-field" 
              placeholder="e.g. John Doe"
              value={customerName}
              onChange={(e) => setCustomerName(e.target.value)}
            />
          </div>
          <div className="pos-input-group">
            <label>Transaction Notes</label>
            <input 
              type="text" 
              className="pos-input-field" 
              placeholder="Special instructions/packaging"
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
            />
          </div>
        </div>

        {/* Payment Methods */}
        <div className="pos-payment-selector">
          <div className="pos-payment-label">Payment Method</div>
          <div className="pos-payment-grid">
            <button 
              type="button" 
              className={`pos-pay-btn ${paymentMethod === 'CASH' ? 'active' : ''}`}
              onClick={() => setPaymentMethod('CASH')}
            >
              <i className="fas fa-money-bill-wave"></i>
              <span>Cash</span>
            </button>
            <button 
              type="button" 
              className={`pos-pay-btn ${paymentMethod === 'UPI' ? 'active' : ''}`}
              onClick={() => setPaymentMethod('UPI')}
            >
              <i className="fas fa-mobile-alt"></i>
              <span>UPI</span>
            </button>
            <button 
              type="button" 
              className={`pos-pay-btn ${paymentMethod === 'CARD' ? 'active' : ''}`}
              onClick={() => setPaymentMethod('CARD')}
            >
              <i className="fas fa-credit-card"></i>
              <span>Card</span>
            </button>
          </div>
        </div>

        {/* Summary Box */}
        <div className="pos-summary-box">
          <div className="pos-summary-row">
            <span>Subtotal</span>
            <span>₹{subtotal.toFixed(2)}</span>
          </div>
          {totalDiscount > 0 && (
            <div className="pos-summary-row discount">
              <span>Discounts</span>
              <span>-₹{totalDiscount.toFixed(2)}</span>
            </div>
          )}
          <div className="pos-summary-row total">
            <span>Grand Total</span>
            <span>₹{grandTotal.toFixed(2)}</span>
          </div>
        </div>

        {/* Submit */}
        <button 
          className="pos-checkout-btn" 
          disabled={cart.length === 0 || submitting}
          onClick={handleCheckout}
        >
          {submitting ? (
            <>
              <i className="fas fa-spinner fa-spin"></i> Processing...
            </>
          ) : (
            <>
              <i className="fas fa-check-circle"></i> Complete Sale
            </>
          )}
        </button>
      </div>

      {/* RECEIPT DIALOG MODAL */}
      {receipt && (
        <div className="pos-modal-backdrop">
          <div className="pos-modal">
            <div className="pos-modal-header">
              <h3>Checkout Success</h3>
              <button className="pos-modal-close" onClick={() => setReceipt(null)}>×</button>
            </div>
            <div className="pos-modal-body">
              <div className="pos-success-check">
                <i className="fas fa-check-circle"></i>
                <h3>Sale Recorded!</h3>
              </div>

              {/* Thermal Receipt Paper */}
              <div className="pos-receipt-paper" id="pos-print-receipt">
                <div className="pos-receipt-title">DRINKMART SHOP</div>
                <div className="pos-receipt-subtitle">123 Street Road, Shop Owner POS Terminal</div>
                
                <div className="pos-receipt-meta">
                  <div>
                    <span>Order No:</span>
                    <span>{receipt.orderNumber}</span>
                  </div>
                  <div>
                    <span>Date:</span>
                    <span>{new Date(receipt.orderDate).toLocaleString()}</span>
                  </div>
                  <div>
                    <span>Customer:</span>
                    <span>{receipt.customerName}</span>
                  </div>
                  <div>
                    <span>Status:</span>
                    <span>PAID</span>
                  </div>
                </div>

                <div className="pos-receipt-divider"></div>

                <div className="pos-receipt-items">
                  {receipt.items.map((item, idx) => (
                    <div key={idx} className="pos-receipt-item-row">
                      <div className="pos-receipt-item-details">
                        <span>{item.productName}</span>
                        <span>₹{item.totalPrice.toFixed(2)}</span>
                      </div>
                      <div className="pos-receipt-item-calculation">
                        {item.quantity} x ₹{item.unitPrice.toFixed(2)}
                        {item.discountPercentage > 0 && ` (Less ${item.discountPercentage}%)`}
                      </div>
                    </div>
                  ))}
                </div>

                <div className="pos-receipt-divider"></div>

                <div className="pos-receipt-totals">
                  <div>
                    <span>Subtotal:</span>
                    <span>₹{receipt.totalAmount.toFixed(2)}</span>
                  </div>
                  {receipt.discountAmount > 0 && (
                    <div>
                      <span>Discount:</span>
                      <span>-₹{receipt.discountAmount.toFixed(2)}</span>
                    </div>
                  )}
                  <div className="grand-total">
                    <span>Grand Total:</span>
                    <span>₹{receipt.finalAmount.toFixed(2)}</span>
                  </div>
                </div>

                <div className="pos-receipt-divider"></div>

                <div className="pos-receipt-meta" style={{marginTop: '8px'}}>
                  <div>
                    <span>Payment Mode:</span>
                    <span>{receipt.paymentMethod}</span>
                  </div>
                  {receipt.transactionId && (
                    <div>
                      <span>Txn Ref:</span>
                      <span>{receipt.transactionId}</span>
                    </div>
                  )}
                </div>

                <div className="pos-receipt-footer">
                  Thank You for Shopping!<br />
                  Log audit code: SUCCESS
                </div>
              </div>

              {/* Action Buttons */}
              <div className="pos-receipt-actions">
                <button className="pos-receipt-btn print" onClick={handlePrint}>
                  <i className="fas fa-print"></i> Print Receipt
                </button>
                <button className="pos-receipt-btn close-sale" onClick={() => setReceipt(null)}>
                  Close
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* STOCK AUDIT LOGS DIALOG MODAL */}
      {showLogsModal && (
        <div className="pos-modal-backdrop">
          <div className="pos-modal pos-audit-modal">
            <div className="pos-modal-header">
              <h3><i className="fas fa-history"></i> Stock Audit Logs Trail</h3>
              <button className="pos-modal-close" onClick={() => setShowLogsModal(false)}>×</button>
            </div>
            <div className="pos-modal-body">
              {loadingLogs ? (
                <div style={{textAlign:'center', padding:'40px'}}><i className="fas fa-spinner fa-spin fa-2x"></i></div>
              ) : (
                <div className="pos-audit-table-wrapper">
                  <table className="pos-audit-table">
                    <thead>
                      <tr>
                        <th>Date & Time</th>
                        <th>Performed By</th>
                        <th>Action</th>
                        <th>Product</th>
                        <th>Quantity Change</th>
                        <th>Audit Stock Levels</th>
                        <th>Transaction Details</th>
                      </tr>
                    </thead>
                    <tbody>
                      {auditLogs.length === 0 ? (
                        <tr>
                          <td colSpan="7" style={{textAlign:'center'}}>No stock changes logged.</td>
                        </tr>
                      ) : (
                        auditLogs.map(log => {
                          const actionClass = log.action.toLowerCase();
                          const isNegative = log.quantityChanged < 0;
                          
                          return (
                            <tr key={log.id}>
                              <td>{new Date(log.timestamp).toLocaleString()}</td>
                              <td>{log.performedBy}</td>
                              <td>
                                <span className={`pos-audit-badge ${actionClass}`}>
                                  {log.action}
                                </span>
                              </td>
                              <td>{log.productName} (ID: {log.productId})</td>
                              <td>
                                <span className={`pos-audit-qty ${isNegative ? 'negative' : 'positive'}`}>
                                  {isNegative ? '' : '+'}{log.quantityChanged}
                                </span>
                              </td>
                              <td>{log.previousStock} → {log.newStock}</td>
                              <td>{log.details || 'N/A'}</td>
                            </tr>
                          );
                        })
                      )}
                    </tbody>
                  </table>
                </div>
              )}
              <div style={{marginTop: '20px', display:'flex', justifyContent: 'flex-end'}}>
                <button className="pos-receipt-btn close-sale" style={{flex:'initial', minWidth:'120px'}} onClick={() => setShowLogsModal(false)}>
                  Close
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default POS;
