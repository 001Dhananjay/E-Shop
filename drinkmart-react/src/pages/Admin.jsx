import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';

const API_BASE = 'http://localhost:8080';

const getImageUrl = (url) => {
  if (!url) return '';
  if (url.startsWith('http')) return url;
  return `${API_BASE}${url.startsWith('/') ? '' : '/'}${url}`;
};

const Admin = () => {
  const [stats, setStats] = useState(null);
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingProduct, setEditingProduct] = useState(null);
  const [formData, setFormData] = useState({
    productName: '', brand: '', description: '', categoryId: '', 
    price: '', stock: '', flavor: '', volume: '', discountPercentage: 0
  });
  
  const [selectedFile, setSelectedFile] = useState(null);
  const [previewUrl, setPreviewUrl] = useState('');
  
  const navigate = useNavigate();

  useEffect(() => {
    const user = JSON.parse(localStorage.getItem('drinkmart_user'));
    if (!user || !user.roles.includes('ROLE_ADMIN')) {
      navigate('/login');
      return;
    }
    fetchData();
  }, [navigate]);

  const fetchData = async () => {
    try {
      const [statsRes, prodRes, catRes] = await Promise.all([
        api.get('/admin/dashboard'),
        api.get('/products'),
        api.get('/categories')
      ]);
      setStats(statsRes.data);
      setProducts(prodRes.data.content || prodRes.data);
      setCategories(catRes.data);
    } catch (error) {
      console.error('Admin fetch failed', error);
    } finally {
      setLoading(false);
    }
  };

  const handleOpenModal = (product = null) => {
    setSelectedFile(null);
    setPreviewUrl(product?.imageUrl || '');
    if (product) {
      setEditingProduct(product);
      setFormData({
        productName: product.productName,
        brand: product.brand,
        description: product.description,
        categoryId: product.categoryId,
        price: product.price,
        stock: product.stock,
        flavor: product.flavor,
        volume: product.volume,
        discountPercentage: product.discountPercentage
      });
    } else {
      setEditingProduct(null);
      setFormData({
        productName: '', brand: '', description: '', categoryId: categories[0]?.id || '', 
        price: '', stock: '', flavor: '', volume: '', discountPercentage: 0
      });
    }
    setIsModalOpen(true);
  };

  const handleFileChange = (e) => {
    const file = e.target.files[0];
    if (file) {
      setSelectedFile(file);
      setPreviewUrl(URL.createObjectURL(file));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      let productId;
      if (editingProduct) {
        await api.put(`/admin/products/${editingProduct.id}`, formData);
        productId = editingProduct.id;
      } else {
        const response = await api.post('/admin/products', formData);
        productId = response.data.id;
      }

      // If a file is selected, upload it
      if (selectedFile) {
        const imageFormData = new FormData();
        imageFormData.append('file', selectedFile);
        await api.post(`/admin/products/${productId}/image`, imageFormData, {
          headers: { 'Content-Type': 'multipart/form-data' }
        });
      }

      setIsModalOpen(false);
      fetchData(); 
    } catch (error) {
      alert('Operation failed: ' + (error.message || 'Error saving product'));
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this product?')) {
      try {
        await api.delete(`/admin/products/${id}`);
        fetchData(); // Refresh list
      } catch (error) {
        alert('Delete failed: ' + (error.message || 'Unknown error'));
      }
    }
  };

  if (loading) return <div style={{padding:'100px', textAlign:'center'}}><i className="fas fa-spinner fa-spin fa-3x"></i></div>;

  return (
    <div className="admin-layout">
      <aside className="admin-sidebar">
        <div style={{padding:'20px 15px', display:'flex', alignItems:'center', gap:'10px', borderBottom:'1px solid var(--border-color)', marginBottom:'20px'}}>
          <span style={{fontSize:'24px'}}>🥤</span>
          <span style={{fontFamily:'var(--font-heading)', fontWeight:800, fontSize:'18px', color:'#fff', letterSpacing:'0.5px'}}>DrinkMart Admin</span>
        </div>
        <nav className="sidebar-nav">
          <a href="#" className="active" onClick={(e) => e.preventDefault()}>
            <i className="fas fa-box"></i> Products CRUD
          </a>
          <a href="#" onClick={(e) => { e.preventDefault(); navigate('/admin/analytics'); }}>
            <i className="fas fa-chart-line"></i> Sales Analytics
          </a>
          <a href="#" onClick={(e) => { e.preventDefault(); navigate('/admin/pos'); }}>
            <i className="fas fa-cash-register"></i> Offline POS
          </a>
          <a href="#" onClick={(e) => { e.preventDefault(); navigate('/'); }}>
            <i className="fas fa-shopping-basket"></i> Back to Store
          </a>
        </nav>
      </aside>

      <main className="admin-content">
        <div style={{display:'flex', justifyContent:'space-between', alignItems:'center', marginBottom:'var(--space-xl)'}}>
          <h2>Admin Dashboard</h2>
          <button className="btn btn-primary" onClick={() => handleOpenModal()}>
            <i className="fas fa-plus"></i> Add New Product
          </button>
        </div>

        <div className="stats-grid">
          <div className="stat-card glass-card">
            <div className="stat-icon green"><i className="fas fa-box"></i></div>
            <div className="stat-value">{stats?.totalProducts || 0}</div>
            <div className="stat-label">Total Products</div>
          </div>
          <div className="stat-card glass-card">
            <div className="stat-icon red"><i className="fas fa-exclamation-triangle"></i></div>
            <div className="stat-value">{stats?.lowStockProductCount || 0}</div>
            <div className="stat-label">Low Stock Alerts</div>
          </div>
          <div className="stat-card glass-card">
            <div className="stat-icon yellow"><i className="fas fa-users"></i></div>
            <div className="stat-value">{stats?.totalUsers || 0}</div>
            <div className="stat-label">Registered Users</div>
          </div>
        </div>

        <div className="admin-table-wrapper">
          <div className="admin-table-header">
            <h3>Product Management</h3>
          </div>
          <table className="admin-table">
            <thead>
              <tr>
                <th>Product</th>
                <th>Category</th>
                <th>Price</th>
                <th>Stock</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {products.map(p => (
                <tr key={p.id}>
                  <td><strong>{p.productName}</strong><br/><small style={{color:'var(--text-muted)'}}>{p.brand}</small></td>
                  <td>{p.categoryName}</td>
                  <td>₹{p.price}</td>
                  <td>
                    <span className={`badge ${p.stock > 10 ? 'badge-success' : 'badge-warning'}`}>
                      {p.stock}
                    </span>
                  </td>
                  <td className="actions">
                    <button className="action-btn edit" onClick={() => handleOpenModal(p)} title="Edit">
                      <i className="fas fa-edit"></i>
                    </button>
                    <button className="action-btn delete" onClick={() => handleDelete(p.id)} title="Delete">
                      <i className="fas fa-trash"></i>
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </main>

      {/* Modal for Add/Edit */}
      {isModalOpen && (
        <div className="modal-overlay" style={{
          position:'fixed', inset:0, background:'rgba(0,0,0,0.8)', 
          display:'flex', alignItems:'center', justifyContent:'center', zIndex:1000,
          backdropFilter: 'blur(10px)'
        }}>
          <div className="glass-card" style={{width:'100%', maxWidth:'600px', padding:'var(--space-2xl)', maxHeight:'90vh', overflowY:'auto'}}>
            <h3 style={{marginBottom:'var(--space-xl)'}}>{editingProduct ? 'Edit Product' : 'Add New Product'}</h3>
            <form onSubmit={handleSubmit}>
              <div className="form-row">
                <div className="form-group">
                  <label className="form-label">Product Name</label>
                  <input className="form-input" required value={formData.productName} onChange={(e) => setFormData({...formData, productName: e.target.value})} />
                </div>
                <div className="form-group">
                  <label className="form-label">Brand</label>
                  <input className="form-input" required value={formData.brand} onChange={(e) => setFormData({...formData, brand: e.target.value})} />
                </div>
              </div>
              <div className="form-group">
                <label className="form-label">Description</label>
                <textarea className="form-input" rows="3" value={formData.description} onChange={(e) => setFormData({...formData, description: e.target.value})}></textarea>
              </div>
              <div className="form-row">
                <div className="form-group">
                  <label className="form-label">Category</label>
                  <select className="form-input" value={formData.categoryId} onChange={(e) => setFormData({...formData, categoryId: e.target.value})}>
                    {categories.map(cat => <option key={cat.id} value={cat.id}>{cat.categoryName}</option>)}
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Volume (e.g. 500ml)</label>
                  <input className="form-input" value={formData.volume} onChange={(e) => setFormData({...formData, volume: e.target.value})} />
                </div>
              </div>
              <div className="form-row">
                <div className="form-group">
                  <label className="form-label">Price (₹)</label>
                  <input type="number" className="form-input" required value={formData.price} onChange={(e) => setFormData({...formData, price: e.target.value})} />
                </div>
                <div className="form-group">
                  <label className="form-label">Stock Qty</label>
                  <input type="number" className="form-input" required value={formData.stock} onChange={(e) => setFormData({...formData, stock: e.target.value})} />
                </div>
              </div>

              <div className="form-group" style={{marginTop:'var(--space-md)'}}>
                <label className="form-label">Product Image</label>
                <div style={{display:'flex', gap:'var(--space-md)', alignItems:'center'}}>
                  <div style={{
                    width:'80px', height:'80px', borderRadius:'var(--radius-md)', 
                    background:'rgba(255,255,255,0.05)', border:'1px solid var(--border-color)',
                    display:'flex', alignItems:'center', justifyContent:'center', overflow:'hidden'
                  }}>
                    {previewUrl ? <img src={previewUrl.startsWith('blob:') ? previewUrl : getImageUrl(previewUrl)} style={{width:'100%', height:'100%', objectFit:'cover'}} /> : <i className="fas fa-image" style={{opacity:0.3}}></i>}
                  </div>
                  <input type="file" accept="image/*" onChange={handleFileChange} style={{fontSize:'var(--text-xs)'}} />
                </div>
              </div>
              <div style={{display:'flex', gap:'var(--space-md)', marginTop:'var(--space-xl)'}}>
                <button type="submit" className="btn btn-primary" style={{flex:1}}>Save Product</button>
                <button type="button" className="btn btn-secondary" onClick={() => setIsModalOpen(false)}>Cancel</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default Admin;
