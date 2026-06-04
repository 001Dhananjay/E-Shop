import { useState, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import api from '../services/api';
import ProductCard from '../components/ProductCard';

const Products = () => {
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchParams, setSearchParams] = useSearchParams();
  const [sortBy, setSortBy] = useState('newest');
  
  const currentCat = searchParams.get('cat') || 'all';
  const searchQuery = searchParams.get('search') || '';

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [prodRes, catRes] = await Promise.all([
          api.get('/products'),
          api.get('/categories')
        ]);
        setProducts(prodRes.data.content || prodRes.data);
        setCategories(catRes.data);
      } catch (error) {
        console.error('Fetch failed', error);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  const filteredProducts = products
    .filter(p => {
      const matchCat = currentCat === 'all' || p.categoryName.toLowerCase().replace(/\s+/g, '-') === currentCat;
      const matchSearch = searchQuery === '' || p.productName.toLowerCase().includes(searchQuery.toLowerCase());
      return matchCat && matchSearch;
    })
    .sort((a, b) => {
      if (sortBy === 'price-low') return a.price - b.price;
      if (sortBy === 'price-high') return b.price - a.price;
      if (sortBy === 'newest') return b.id - a.id;
      return 0;
    });

  return (
    <main style={{paddingTop: 'var(--header-height)'}}>
      <div className="page-header">
        <div className="container">
          <h1>Explore Products</h1>
          <p>Find your favorite drinks and snacks</p>
        </div>
      </div>

      <div className="container">
        <div className="filter-bar">
          <div className="filter-chips">
            <button 
              className={`chip ${currentCat === 'all' ? 'active' : ''}`}
              onClick={() => setSearchParams({})}
            >
              All
            </button>
            {categories.map(cat => (
              <button 
                key={cat.id}
                className={`chip ${currentCat === cat.categoryName.toLowerCase().replace(/\s+/g, '-') ? 'active' : ''}`}
                onClick={() => setSearchParams({ cat: cat.categoryName.toLowerCase().replace(/\s+/g, '-') })}
              >
                {cat.categoryName}
              </button>
            ))}
          </div>
          <select 
            className="sort-select" 
            value={sortBy} 
            onChange={(e) => setSortBy(e.target.value)}
          >
            <option value="newest">Newest First</option>
            <option value="price-low">Price: Low to High</option>
            <option value="price-high">Price: High to Low</option>
          </select>
        </div>

        {loading ? (
          <div style={{textAlign:'center', padding:'var(--space-4xl)'}}>
            <i className="fas fa-spinner fa-spin fa-3x" style={{color:'var(--primary)'}}></i>
          </div>
        ) : (
          <div className="products-grid">
            {filteredProducts.map(p => (
              <ProductCard key={p.id} product={p} />
            ))}
            {filteredProducts.length === 0 && (
              <div style={{gridColumn:'1/-1', textAlign:'center', padding:'var(--space-4xl)', color:'var(--text-muted)'}}>
                <i className="fas fa-search fa-3x" style={{marginBottom:'var(--space-md)'}}></i>
                <p>No products found in this category.</p>
              </div>
            )}
          </div>
        )}
      </div>
    </main>
  );
};

export default Products;
