import { BrowserRouter as Router, Routes, Route, useLocation } from 'react-router-dom';
import Header from './components/Header';
import Footer from './components/Footer';
import Home from './pages/Home';
import Products from './pages/Products';
import Login from './pages/Login';
import Register from './pages/Register';
import ProductDetail from './pages/ProductDetail';
import Admin from './pages/Admin';
import SalesAnalytics from './pages/SalesAnalytics';
import POS from './pages/POS';
import About from './pages/About';
import Contact from './pages/Contact';
import './index.css';

// Component to handle layout logic (showing/hiding header/footer on certain pages)
const AppLayout = () => {
  const location = useLocation();
  const hideHeaderFooter = ['/login', '/register', '/admin', '/admin/analytics', '/admin/pos'].includes(location.pathname);

  return (
    <>
      {!hideHeaderFooter && <Header />}
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/products" element={<Products />} />
        <Route path="/product/:id" element={<ProductDetail />} />
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />
        <Route path="/admin" element={<Admin />} />
        <Route path="/admin/analytics" element={<SalesAnalytics />} />
        <Route path="/admin/pos" element={<POS />} />
        <Route path="/about" element={<About />} />
        <Route path="/contact" element={<Contact />} />
      </Routes>
      {!hideHeaderFooter && <Footer />}
    </>
  );
};

function App() {
  return (
    <Router>
      <AppLayout />
    </Router>
  );
}

export default App;
