import { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import api from '../services/api';
const API_BASE = 'http://localhost:8080';

const getImageUrl = (url) => {
  if (!url) return '';
  if (url.startsWith('http') || url.startsWith('blob:')) return url;
  return `${API_BASE}${url.startsWith('/') ? '' : '/'}${url}`;
};

const ProductDetail = () => {
  const { id } = useParams();
  const [product, setProduct] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchProduct = async () => {
      try {
        const response = await api.get(`/products/${id}`);
        setProduct(response.data);
      } catch (error) {
        console.error('Failed to fetch product', error);
      } finally {
        setLoading(false);
      }
    };
    fetchProduct();
  }, [id]);

  if (loading) return <div style={{padding:'100px', textAlign:'center'}}><i className="fas fa-spinner fa-spin fa-3x"></i></div>;
  if (!product) return <div style={{padding:'100px', textAlign:'center'}}><h2>Product not found</h2><Link to="/products" className="btn btn-primary">Back to Products</Link></div>;

  return (
    <main className="product-detail">
      <div className="container">
        <div className="product-detail-grid">
          <div className="product-gallery">
            <div className="gallery-main">
              <img src={getImageUrl(product.imageUrl)} alt={product.productName} />
            </div>
          </div>
          <div className="product-info">
            <div className="brand">{product.brand}</div>
            <h1>{product.productName}</h1>
            <div className="stars" style={{marginBottom:'var(--space-md)'}}>
              {'★'.repeat(Math.floor(product.rating))} <span style={{color:'var(--text-muted)', fontSize:'var(--text-sm)'}}>({product.rating} Rating)</span>
            </div>
            
            <div className="price-block">
              <span className="price-current">₹{product.price - (product.price * product.discountPercentage / 100)}</span>
              {product.discountPercentage > 0 && <span className="price-original">₹{product.price}</span>}
              {product.discountPercentage > 0 && <span className="price-save">Save {product.discountPercentage}%</span>}
            </div>

            <div className="product-meta-grid">
              <div className="meta-item"><div className="label">Volume</div><div className="value">{product.volume}</div></div>
              <div className="meta-item"><div className="label">Flavor</div><div className="value">{product.flavor || 'Original'}</div></div>
              <div className="meta-item"><div className="label">Category</div><div className="value">{product.categoryName}</div></div>
              <div className="meta-item">
                <div className="label">Availability</div>
                <div className="value">
                  <span className={`badge ${product.stock > 0 ? 'badge-success' : 'badge-danger'}`}>
                    {product.stock > 0 ? 'In Stock' : 'Out of Stock'}
                  </span>
                </div>
              </div>
            </div>

            <div className="product-description">
              <h3>Description</h3>
              <p>{product.description || 'No description available for this product.'}</p>
            </div>
            
            <Link to="/products" className="btn btn-secondary" style={{width:'100%', justifyContent:'center'}}>
              <i className="fas fa-arrow-left"></i> Back to Products
            </Link>
          </div>
        </div>
      </div>
    </main>
  );
};

export default ProductDetail;
