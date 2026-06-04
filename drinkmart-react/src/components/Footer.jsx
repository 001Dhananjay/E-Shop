import { Link } from 'react-router-dom';

const Footer = () => {
  return (
    <footer className="footer">
      <div className="container">
        <div className="footer-grid">
          <div className="footer-brand">
            <Link to="/" className="logo">
              <div className="logo-icon">🥤</div>
              <span>DrinkMart</span>
            </Link>
            <p>Your one-stop shop for cold drinks, snacks, chocolates, and more. Quality products at the best prices, delivered fast.</p>
            <div className="footer-social">
              <a href="#" className="social-icon"><i className="fab fa-facebook-f"></i></a>
              <a href="#" className="social-icon"><i className="fab fa-instagram"></i></a>
              <a href="#" className="social-icon"><i className="fab fa-twitter"></i></a>
            </div>
          </div>

          <div className="footer-col">
            <h4>Quick Links</h4>
            <ul>
              <li><Link to="/">Home</Link></li>
              <li><Link to="/products">Products</Link></li>
              <li><Link to="/about">About Us</Link></li>
              <li><Link to="/contact">Contact Us</Link></li>
            </ul>
          </div>

          <div className="footer-col">
            <h4>Categories</h4>
            <ul>
              <li><Link to="/products?cat=cold-drinks">Cold Drinks</Link></li>
              <li><Link to="/products?cat=chocolate">Chocolate</Link></li>
              <li><Link to="/products?cat=snacks">Snacks</Link></li>
            </ul>
          </div>

          <div className="footer-col">
            <h4>Contact Us</h4>
            <div className="footer-contact-item">
              <i className="fas fa-map-marker-alt"></i>
              <span>123 Green Valley Road, Noida</span>
            </div>
            <div className="footer-contact-item">
              <i className="fas fa-phone"></i>
              <span>+91 98765 43210</span>
            </div>
          </div>
        </div>
        <div className="footer-bottom">
          <p>&copy; 2026 DrinkMart. All rights reserved.</p>
        </div>
      </div>
    </footer>
  );
};

export default Footer;
