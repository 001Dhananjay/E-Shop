import { Link } from 'react-router-dom';
const API_BASE = 'http://localhost:8080';

const getImageUrl = (url) => {
  if (!url) return '';
  if (url.startsWith('http') || url.startsWith('blob:')) return url;
  return `${API_BASE}${url.startsWith('/') ? '' : '/'}${url}`;
};

const ProductCard = ({ product }) => {
  const renderStars = (rating) => {
    const full = Math.floor(rating);
    const half = rating % 1 >= 0.5 ? 1 : 0;
    const empty = 5 - full - half;
    return (
      <>
        {'★'.repeat(full)}
        {half ? '★' : ''}
        <span className="star-empty">{'★'.repeat(empty)}</span>
      </>
    );
  };

  return (
    <Link to={`/product/${product.id}`} className="glass-card product-card">
      <div className="product-card-image">
        <img src={getImageUrl(product.imageUrl)} alt={product.productName} />
        {product.discountPercentage > 0 && (
          <div className="product-card-badge">
            <span className="badge badge-discount">{product.discountPercentage}% OFF</span>
          </div>
        )}
        <div className="product-card-stock">
          <span className={`badge ${product.stock > 0 ? 'badge-success' : 'badge-danger'}`}>
            {product.stock > 0 ? 'In Stock' : 'Out of Stock'}
          </span>
        </div>
      </div>
      <div className="product-card-body">
        <div className="product-card-brand">{product.brand}</div>
        <div className="product-card-title">{product.productName}</div>
        <div className="product-card-meta">{product.volume}</div>
        <div className="stars">{renderStars(product.rating)}</div>
        <div className="product-card-footer">
          <div className="product-price">
            <span className="current">₹{product.price - (product.price * product.discountPercentage / 100)}</span>
            {product.discountPercentage > 0 && <span className="original">₹{product.price}</span>}
          </div>
        </div>
      </div>
    </Link>
  );
};

export default ProductCard;
