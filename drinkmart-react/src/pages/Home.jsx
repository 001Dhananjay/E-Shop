import { useState, useEffect, useCallback } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import ProductCard from '../components/ProductCard';

const SLIDES = [
  {
    title: "Ice-Cold Refreshments",
    subtitle: "Chilled cola, sparkling sodas, and pure energy to keep you going.",
    image: "/images/hero_cold_drinks.png",
    badge: "🥤 Best Sellers",
    cat: "cold-drinks"
  },
  {
    title: "Traditional Pan",
    subtitle: "Experience the authentic taste of premium sweet pan and mouth fresheners.",
    image: "/images/hero_pan.png",
    badge: "🍃 Authentic Taste",
    cat: "pan"
  },
  {
    title: "Premium Chocolates",
    subtitle: "Indulge in our collection of artisanal chocolates and sweet treats.",
    image: "/images/hero_chocolate.png",
    badge: "🍫 Sweet Cravings",
    cat: "chocolate"
  },
  {
    title: "Crunchy Biscuits",
    subtitle: "Perfect tea-time companions from classic glucose to premium cookies.",
    image: "/images/hero_biscuits.png",
    badge: "🍪 Tea Time",
    cat: "biscuits"
  },
  {
    title: "Fresh Dairy",
    subtitle: "Pure milk, thick lassi, and fresh dairy products for a healthy lifestyle.",
    image: "/images/hero_dairy.png",
    badge: "🥛 Farm Fresh",
    cat: "dairy-products"
  },
  {
    title: "Spicy Snacks",
    subtitle: "Crunchy namkeen and potato chips for your perfect snack break.",
    image: "/images/hero_snacks.png",
    badge: "🍿 Party Picks",
    cat: "snacks"
  }
];

const Home = () => {
  const [currentSlide, setCurrentSlide] = useState(0);
  const [trending, setTrending] = useState([]);
  const [loading, setLoading] = useState(true);

  const nextSlide = useCallback(() => {
    setCurrentSlide((prev) => (prev + 1) % SLIDES.length);
  }, []);

  useEffect(() => {
    const timer = setInterval(nextSlide, 5000);
    return () => clearInterval(timer);
  }, [nextSlide]);

  useEffect(() => {
    const fetchTrending = async () => {
      try {
        const response = await api.get('/products');
        setTrending((response.data.content || response.data).slice(0, 4));
      } catch (error) {
        console.error('Failed to fetch trending products', error);
      } finally {
        setLoading(false);
      }
    };
    fetchTrending();
  }, []);

  return (
    <main>
      {/* Hero Slider Section */}
      <section className="hero">
        {SLIDES.map((slide, index) => (
          <div 
            key={index} 
            className={`hero-slide ${index === currentSlide ? 'active' : ''}`}
            style={{ 
              opacity: index === currentSlide ? 1 : 0,
              transition: 'opacity 1s ease-in-out',
              position: index === 0 ? 'relative' : 'absolute',
              top: 0, left: 0, width: '100%', height: '100%'
            }}
          >
            <div className="hero-bg" style={{backgroundImage: `url(${slide.image})`}}></div>
            <div className="container hero-content">
              <div className="hero-text">
                <div className="hero-badge">
                  <span className="pulse-dot"></span>
                  <span>{slide.badge}</span>
                </div>
                <h1 className="hero-title">
                  {slide.title.split(' ')[0]}<br />
                  <span className="highlight">{slide.title.split(' ').slice(1).join(' ')}</span>
                </h1>
                <p className="hero-subtitle">{slide.subtitle}</p>
                <div className="hero-actions">
                  <Link to={`/products?cat=${slide.cat}`} className="btn btn-primary btn-lg">Shop Now</Link>
                  <Link to="/products" className="btn btn-secondary btn-lg">View All</Link>
                </div>
              </div>
            </div>
          </div>
        ))}
        
        {/* Slider Dots */}
        <div className="slider-dots">
          {SLIDES.map((_, i) => (
            <button 
              key={i} 
              className={`dot ${i === currentSlide ? 'active' : ''}`}
              onClick={() => setCurrentSlide(i)}
            ></button>
          ))}
        </div>
      </section>

      {/* Categories */}
      <section className="section" id="categories">
        <div className="container">
          <div className="section-header">
            <h2>Shop by Category</h2>
            <p>Browse our wide range of products</p>
          </div>
          <div className="categories-grid">
            {[
              { name: 'Cold Drinks', icon: '🥤', cat: 'cold-drinks' },
              { name: 'Pan', icon: '🍃', cat: 'pan' },
              { name: 'Chocolate', icon: '🍫', cat: 'chocolate' },
              { name: 'Biscuits', icon: '🍪', cat: 'biscuits' },
              { name: 'Dairy', icon: '🥛', cat: 'dairy-products' },
              { name: 'Snacks', icon: '🍿', cat: 'snacks' },
            ].map(cat => (
              <Link key={cat.cat} to={`/products?cat=${cat.cat}`} className="glass-card category-card">
                <div className="cat-icon">{cat.icon}</div>
                <h3>{cat.name}</h3>
              </Link>
            ))}
          </div>
        </div>
      </section>

      {/* Trending Products */}
      <section className="section">
        <div className="container">
          <div className="section-header">
            <h2>Trending Now</h2>
            <p>Popular picks this week</p>
          </div>
          {loading ? (
            <div style={{textAlign:'center', padding:'var(--space-3xl)'}}>
              <i className="fas fa-spinner fa-spin fa-3x" style={{color:'var(--primary)'}}></i>
            </div>
          ) : (
            <div className="products-grid">
              {trending.map(product => (
                <ProductCard key={product.id} product={product} />
              ))}
            </div>
          )}
        </div>
      </section>

      {/* Newsletter */}
      <section className="section">
        <div className="container">
          <div className="newsletter">
            <h2>Stay <span className="text-gradient">Updated</span></h2>
            <p>Subscribe for exclusive offers and new arrivals!</p>
            <form className="newsletter-form" onSubmit={(e) => e.preventDefault()}>
              <input type="email" placeholder="Enter your email" required />
              <button type="submit" className="btn btn-primary">Subscribe</button>
            </form>
          </div>
        </div>
      </section>
    </main>
  );
};

export default Home;
