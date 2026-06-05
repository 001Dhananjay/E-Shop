import { useState, useEffect, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import analyticsApi from '../services/analyticsApi';

/**
 * Helper to format Javascript dates as YYYY-MM-DD in local time
 */
const formatLocalDate = (date) => {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
};

const SalesAnalytics = () => {
  const navigate = useNavigate();

  // Date Filtering State
  const [datePreset, setDatePreset] = useState('last30'); // 'today', 'yesterday', 'last7', 'last30', 'custom'
  const [startDate, setStartDate] = useState(() => {
    const d = new Date();
    d.setDate(d.getDate() - 29); // Default last 30 days
    return formatLocalDate(d);
  });
  const [endDate, setEndDate] = useState(() => formatLocalDate(new Date()));

  // UI States
  const [loading, setLoading] = useState(true);
  const [exportLoading, setExportLoading] = useState(false);
  const [toastMessage, setToastMessage] = useState('');
  const [tableSearch, setTableSearch] = useState('');

  // Dashboard Stats
  const [dashboardStats, setDashboardStats] = useState(null);

  // Sales Trends & payment breakdown charts state
  const [salesChartType, setSalesChartType] = useState('daily'); // 'daily', 'weekly', 'monthly'

  // Lists & Tables
  const [itemWiseSales, setItemWiseSales] = useState([]);
  const [topSellingProducts, setTopSellingProducts] = useState([]);
  const [topRevenueProducts, setTopRevenueProducts] = useState([]);
  const [categorySales, setCategorySales] = useState([]);
  const [inventoryStock, setInventoryStock] = useState([]);
  const [lowStockAlerts, setLowStockAlerts] = useState([]);

  // Canvas Refs
  const salesCanvasRef = useRef(null);
  const paymentCanvasRef = useRef(null);
  
  // Chart Instances
  const salesChartInstanceRef = useRef(null);
  const paymentChartInstanceRef = useRef(null);

  // Auth Guard & Initial Load
  useEffect(() => {
    const user = JSON.parse(localStorage.getItem('drinkmart_user'));
    if (!user || !user.roles.includes('ROLE_ADMIN')) {
      navigate('/login');
      return;
    }
    loadAllData();
  }, [navigate, startDate, endDate]);

  // Load Sales Trend Chart whenever chart type (daily, weekly, monthly) or date changes
  useEffect(() => {
    if (!loading) {
      renderSalesTrendChart();
    }
  }, [loading, salesChartType, startDate, endDate]);

  // Load Payment Breakdown Chart whenever date changes
  useEffect(() => {
    if (!loading) {
      renderPaymentBreakdownChart();
    }
  }, [loading, startDate, endDate]);

  // Cleanup chart instances on unmount
  useEffect(() => {
    return () => {
      if (salesChartInstanceRef.current) salesChartInstanceRef.current.destroy();
      if (paymentChartInstanceRef.current) paymentChartInstanceRef.current.destroy();
    };
  }, []);

  const showToast = (msg) => {
    setToastMessage(msg);
    setTimeout(() => setToastMessage(''), 3000);
  };

  const loadAllData = async () => {
    setLoading(true);
    try {
      // Parallel requests for optimal load performance
      const [
        dashboardRes,
        itemWiseRes,
        topSellingRes,
        topRevenueRes,
        categorySalesRes,
        inventoryRes,
        lowStockRes
      ] = await Promise.all([
        analyticsApi.getSalesDashboard(startDate, endDate),
        analyticsApi.getItemWiseSales(startDate, endDate),
        analyticsApi.getTopSellingProducts(startDate, endDate, 5), // top 5
        analyticsApi.getTopRevenueProducts(startDate, endDate, 5),  // top 5
        analyticsApi.getCategorySales(startDate, endDate),
        analyticsApi.getInventoryTracking(),
        analyticsApi.getLowStockAlerts()
      ]);

      setDashboardStats(dashboardRes.data);
      setItemWiseSales(itemWiseRes.data || []);
      setTopSellingProducts(topSellingRes.data || []);
      setTopRevenueProducts(topRevenueRes.data || []);
      setCategorySales(categorySalesRes.data || []);
      setInventoryStock(inventoryRes.data || []);
      setLowStockAlerts(lowStockRes.data || []);
    } catch (error) {
      console.error('Failed to load analytics data', error);
      showToast('Error: Failed to fetch latest analytics details');
    } finally {
      setLoading(false);
    }
  };

  // Preset Date range picker selector helper
  const handlePresetChange = (preset) => {
    setDatePreset(preset);
    if (preset === 'custom') return;

    const today = new Date();
    let start = new Date();
    let end = new Date();

    switch (preset) {
      case 'today':
        // Today bounds
        break;
      case 'yesterday':
        start.setDate(today.getDate() - 1);
        end.setDate(today.getDate() - 1);
        break;
      case 'last7':
        start.setDate(today.getDate() - 6);
        break;
      case 'last30':
        start.setDate(today.getDate() - 29);
        break;
      default:
        break;
    }

    setStartDate(formatLocalDate(start));
    setEndDate(formatLocalDate(end));
  };

  // Rendering Line/Bar Chart for Revenue Trends using Chart.js
  const renderSalesTrendChart = async () => {
    try {
      let chartData;
      if (salesChartType === 'daily') {
        const res = await analyticsApi.getDailySalesChart(startDate, endDate);
        chartData = res.data;
      } else if (salesChartType === 'weekly') {
        const res = await analyticsApi.getWeeklySalesChart(8); // last 8 weeks
        chartData = res.data;
      } else {
        const res = await analyticsApi.getMonthlySalesChart(6); // last 6 months
        chartData = res.data;
      }

      if (!chartData || !salesCanvasRef.current) return;

      if (salesChartInstanceRef.current) {
        salesChartInstanceRef.current.destroy();
      }

      // Check if global Chart is available
      if (!window.Chart) {
        console.error('Chart.js library not loaded yet');
        return;
      }

      const ctx = salesCanvasRef.current.getContext('2d');
      const isLine = salesChartType === 'daily';

      salesChartInstanceRef.current = new window.Chart(ctx, {
        type: isLine ? 'line' : 'bar',
        data: {
          labels: chartData.labels,
          datasets: [{
            label: 'Sales Revenue',
            data: chartData.values,
            borderColor: '#00e676',
            backgroundColor: isLine ? 'rgba(0, 230, 118, 0.1)' : 'rgba(0, 230, 118, 0.6)',
            tension: 0.45,
            fill: isLine,
            borderWidth: 3,
            borderRadius: isLine ? 0 : 4,
            pointBackgroundColor: '#00e676',
            pointBorderColor: '#fff',
            pointHoverRadius: 7
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: { display: false },
            tooltip: {
              backgroundColor: '#111827',
              titleColor: '#fff',
              bodyColor: '#00e676',
              borderColor: 'rgba(255,255,255,0.08)',
              borderWidth: 1,
              callbacks: {
                label: (context) => ` ₹${context.raw.toLocaleString('en-IN', { minimumFractionDigits: 2 })}`
              }
            }
          },
          scales: {
            x: {
              grid: { color: 'rgba(255, 255, 255, 0.04)' },
              ticks: { color: '#94a3b8', font: { size: 10 } }
            },
            y: {
              grid: { color: 'rgba(255, 255, 255, 0.04)' },
              ticks: {
                color: '#94a3b8',
                font: { size: 10 },
                callback: (val) => '₹' + val
              }
            }
          }
        }
      });
    } catch (err) {
      console.error('Failed to plot sales trend chart', err);
    }
  };

  // Rendering Doughnut Chart for Payment Methods distribution using Chart.js
  const renderPaymentBreakdownChart = async () => {
    try {
      const res = await analyticsApi.getPaymentMethodDistribution(startDate, endDate);
      const chartData = res.data;

      if (!chartData || !paymentCanvasRef.current || chartData.labels.length === 0) return;

      if (paymentChartInstanceRef.current) {
        paymentChartInstanceRef.current.destroy();
      }

      if (!window.Chart) return;

      const ctx = paymentCanvasRef.current.getContext('2d');
      paymentChartInstanceRef.current = new window.Chart(ctx, {
        type: 'doughnut',
        data: {
          labels: chartData.labels,
          datasets: [{
            data: chartData.values,
            backgroundColor: [
              '#00e676', // UPI (Green)
              '#f59e0b', // Cash (Amber)
              '#00b0ff', // Card (Blue)
              '#9333ea', // Net Banking (Purple)
              '#ef4444'  // Default
            ],
            borderWidth: 2,
            borderColor: '#111827',
            hoverOffset: 6
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              position: 'right',
              labels: {
                color: '#94a3b8',
                boxWidth: 12,
                font: { size: 11, family: 'Inter' },
                padding: 15
              }
            },
            tooltip: {
              backgroundColor: '#111827',
              borderColor: 'rgba(255,255,255,0.08)',
              borderWidth: 1,
              callbacks: {
                label: (context) => ` ${context.label}: ₹${context.raw.toLocaleString('en-IN')}`
              }
            }
          },
          cutout: '72%'
        }
      });
    } catch (err) {
      console.error('Failed to plot payment breakdown chart', err);
    }
  };

  // Export report triggering downloads
  const handleExport = async (format) => {
    setExportLoading(true);
    showToast(`Generating ${format.toUpperCase()} report...`);
    try {
      const blob = await analyticsApi.exportReport(format, startDate, endDate);
      const fileUrl = window.URL.createObjectURL(blob);
      const tempLink = document.createElement('a');
      tempLink.href = fileUrl;
      
      const fileExtension = format === 'excel' ? 'xlsx' : format;
      tempLink.setAttribute('download', `DrinkMart_Sales_Report_${startDate}_to_${endDate}.${fileExtension}`);
      document.body.appendChild(tempLink);
      tempLink.click();
      document.body.removeChild(tempLink);
      window.URL.revokeObjectURL(fileUrl);
      
      showToast(`✅ ${format.toUpperCase()} report downloaded successfully!`);
    } catch (error) {
      console.error('Report download failed', error);
      showToast('❌ Export failed. Please try again.');
    } finally {
      setExportLoading(false);
    }
  };

  // Filtered Item Wise Sales Table rows based on search
  const filteredSalesRows = itemWiseSales.filter(item => 
    item.productName.toLowerCase().includes(tableSearch.toLowerCase()) ||
    item.categoryName.toLowerCase().includes(tableSearch.toLowerCase())
  );

  return (
    <div className="analytics-layout">
      {/* Sidebar - Matching Admin sidebar styles */}
      <aside className="admin-sidebar">
        <div style={{padding:'20px 15px', display:'flex', alignItems:'center', gap:'10px', borderBottom:'1px solid var(--border-color)', marginBottom:'20px'}}>
          <span style={{fontSize:'24px'}}>🥤</span>
          <span style={{fontFamily:'var(--font-heading)', fontWeight:800, fontSize:'18px', color:'#fff', letterSpacing:'0.5px'}}>DrinkMart Admin</span>
        </div>
        <nav className="sidebar-nav">
          <a href="#" onClick={(e) => { e.preventDefault(); navigate('/admin'); }}>
            <i className="fas fa-box"></i> Products CRUD
          </a>
          <a href="#" className="active" onClick={(e) => e.preventDefault()}>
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

      {/* Main Content Dashboard */}
      <main className="analytics-content">
        
        {/* Header Panel */}
        <header className="analytics-header">
          <div className="analytics-title">
            <h2>Sales Analytics & Daily Reporting</h2>
            <p>Monitor shop performance, revenue logs, payment distribution, and track inventory levels.</p>
          </div>

          <div style={{display:'flex', gap:'var(--space-sm)', alignItems:'center'}}>
            {/* Range Preset Buttons */}
            <div className="filter-bar">
              <div className="date-preset-buttons">
                <button className={`preset-btn ${datePreset === 'today' ? 'active' : ''}`} onClick={() => handlePresetChange('today')}>Today</button>
                <button className={`preset-btn ${datePreset === 'yesterday' ? 'active' : ''}`} onClick={() => handlePresetChange('yesterday')}>Yesterday</button>
                <button className={`preset-btn ${datePreset === 'last7' ? 'active' : ''}`} onClick={() => handlePresetChange('last7')}>7 Days</button>
                <button className={`preset-btn ${datePreset === 'last30' ? 'active' : ''}`} onClick={() => handlePresetChange('last30')}>30 Days</button>
                <button className={`preset-btn ${datePreset === 'custom' ? 'active' : ''}`} onClick={() => handlePresetChange('custom')}>Custom</button>
              </div>

              {/* Custom Datepicker inputs */}
              {datePreset === 'custom' && (
                <div className="custom-date-inputs">
                  <label>From:</label>
                  <input type="date" className="date-input" value={startDate} onChange={(e) => setStartDate(e.target.value)} />
                  <label>To:</label>
                  <input type="date" className="date-input" value={endDate} onChange={(e) => setEndDate(e.target.value)} />
                </div>
              )}
            </div>

            {/* Export Dropdown */}
            <div className="export-dropdown">
              <button className="export-btn" disabled={exportLoading}>
                <i className={exportLoading ? "fas fa-circle-notch fa-spin" : "fas fa-download"}></i> Export Report
              </button>
              <div className="export-menu">
                <button className="export-item" onClick={() => handleExport('pdf')}>
                  <i className="far fa-file-pdf" style={{color:'#ef4444'}}></i> PDF Document
                </button>
                <button className="export-item" onClick={() => handleExport('excel')}>
                  <i className="far fa-file-excel" style={{color:'#22c55e'}}></i> Excel Sheet
                </button>
                <button className="export-item" onClick={() => handleExport('csv')}>
                  <i className="fas fa-file-csv" style={{color:'#3b82f6'}}></i> CSV File
                </button>
              </div>
            </div>
          </div>
        </header>

        {loading ? (
          <div className="spinner-container">
            <i className="fas fa-circle-notch spinner-icon"></i>
            <p>Aggregating daily sales, payment ledgers, and inventory data...</p>
          </div>
        ) : (
          <>
            {/* KPI Cards Grid */}
            <div className="analytics-stats-grid">
              {/* Total Revenue */}
              <div className="analytics-stat-card sales">
                <div className="stat-card-header">
                  <span>Gross Sales Revenue</span>
                  <i className="fas fa-rupee-sign"></i>
                </div>
                <div className="stat-card-body">
                  <span className="stat-card-value">₹{(dashboardStats?.totalCollection || 0).toLocaleString('en-IN', { maximumFractionDigits: 2 })}</span>
                  {dashboardStats?.salesGrowthPercentage !== undefined && (
                    <span className={`stat-card-trend ${dashboardStats.salesGrowthPercentage >= 0 ? 'up' : 'down'}`}>
                      <i className={dashboardStats.salesGrowthPercentage >= 0 ? "fas fa-arrow-trend-up" : "fas fa-arrow-trend-down"}></i>
                      {Math.abs(dashboardStats.salesGrowthPercentage)}%
                    </span>
                  )}
                </div>
                <div className="stat-card-footer">
                  Compared to previous period
                </div>
              </div>

              {/* Net Profit */}
              <div className="analytics-stat-card profit">
                <div className="stat-card-header">
                  <span>Net Estimated Profit</span>
                  <i className="fas fa-hand-holding-dollar"></i>
                </div>
                <div className="stat-card-body">
                  <span className="stat-card-value">₹{(dashboardStats?.totalProfit || 0).toLocaleString('en-IN', { maximumFractionDigits: 2 })}</span>
                  <span className="stat-card-trend up" style={{fontSize: '11px'}}>
                    Margin: {dashboardStats?.totalCollection > 0 ? ((dashboardStats.totalProfit / dashboardStats.totalCollection) * 100).toFixed(1) : 0}%
                  </span>
                </div>
                <div className="stat-card-footer">
                  Calculated from unit cost price
                </div>
              </div>

              {/* Total Orders */}
              <div className="analytics-stat-card orders">
                <div className="stat-card-header">
                  <span>Total Order Volume</span>
                  <i className="fas fa-shopping-cart"></i>
                </div>
                <div className="stat-card-body">
                  <span className="stat-card-value">{dashboardStats?.totalOrders || 0}</span>
                  {dashboardStats?.orderGrowthPercentage !== undefined && (
                    <span className={`stat-card-trend ${dashboardStats.orderGrowthPercentage >= 0 ? 'up' : 'down'}`}>
                      <i className={dashboardStats.orderGrowthPercentage >= 0 ? "fas fa-arrow-trend-up" : "fas fa-arrow-trend-down"}></i>
                      {Math.abs(dashboardStats.orderGrowthPercentage)}%
                    </span>
                  )}
                </div>
                <div className="stat-card-footer">
                  Completed: {dashboardStats?.completedOrders || 0} | Cancelled: {dashboardStats?.cancelledOrders || 0}
                </div>
              </div>

              {/* Stock Health */}
              <div className="analytics-stat-card stock" onClick={() => navigate('/admin')}>
                <div className="stat-card-header" style={{cursor: 'pointer'}}>
                  <span>Inventory Warnings</span>
                  <i className="fas fa-triangle-exclamation"></i>
                </div>
                <div className="stat-card-body">
                  <span className="stat-card-value">{lowStockAlerts.length}</span>
                  {lowStockAlerts.length > 0 ? (
                    <span className="stat-card-trend down" style={{fontSize:'10px', textTransform:'uppercase'}}>Low Stock</span>
                  ) : (
                    <span className="stat-card-trend up" style={{fontSize:'10px', textTransform:'uppercase'}}>Optimal</span>
                  )}
                </div>
                <div className="stat-card-footer">
                  Low stock threshold: 10 units
                </div>
              </div>
            </div>

            {/* Graphs Grid */}
            <div className="analytics-charts-grid">
              {/* Sales Revenue Trend Chart */}
              <div className="analytics-chart-card">
                <div className="chart-card-header">
                  <h3>Revenue & Order Trends</h3>
                  <div className="chart-actions">
                    <button className={`chart-toggle-btn ${salesChartType === 'daily' ? 'active' : ''}`} onClick={() => setSalesChartType('daily')}>Daily</button>
                    <button className={`chart-toggle-btn ${salesChartType === 'weekly' ? 'active' : ''}`} onClick={() => setSalesChartType('weekly')}>Weekly</button>
                    <button className={`chart-toggle-btn ${salesChartType === 'monthly' ? 'active' : ''}`} onClick={() => setSalesChartType('monthly')}>Monthly</button>
                  </div>
                </div>
                <div className="chart-container">
                  <canvas ref={salesCanvasRef}></canvas>
                </div>
              </div>

              {/* Payment Methods Doughnut Chart */}
              <div className="analytics-chart-card">
                <div className="chart-card-header">
                  <h3>Collection Channels</h3>
                </div>
                <div className="chart-container">
                  <canvas ref={paymentCanvasRef}></canvas>
                </div>
                <div style={{marginTop: 'var(--space-md)', borderTop: '1px solid var(--border-color)', paddingTop: 'var(--space-md)', display:'flex', justifyContent:'space-around', fontSize:'11px', color:'var(--text-secondary)'}}>
                  <div>
                    <span style={{color: 'var(--success)', fontWeight:'700'}}>Online:</span> ₹{(dashboardStats?.totalOnlineCollection || 0).toLocaleString('en-IN')}
                  </div>
                  <div>
                    <span style={{color: 'var(--warning)', fontWeight:'700'}}>Cash:</span> ₹{(dashboardStats?.totalCashCollection || 0).toLocaleString('en-IN')}
                  </div>
                </div>
              </div>
            </div>

            {/* Best Sellers and Category Sales Grid */}
            <div className="analytics-lists-grid">
              {/* Top Selling Products */}
              <div className="list-card">
                <div className="list-card-header">
                  <h3>🔥 Top 5 Best-Selling Products</h3>
                </div>
                <div className="list-items">
                  {topSellingProducts.length > 0 ? (
                    topSellingProducts.map((p, idx) => (
                      <div className="list-item" key={p.productId}>
                        <div className="list-item-info">
                          <span className={`list-item-rank rank-${idx + 1}`}>{idx + 1}</span>
                          <div className="list-item-details">
                            <span className="list-item-name">{p.productName}</span>
                            <span className="list-item-meta">Product ID: #{p.productId}</span>
                          </div>
                        </div>
                        <div className="list-item-stats">
                          <span className="list-item-value">{p.quantitySold} Sold</span>
                          <span className="list-item-subvalue">Rev: ₹{p.totalRevenue.toLocaleString('en-IN')}</span>
                        </div>
                      </div>
                    ))
                  ) : (
                    <div style={{color:'var(--text-muted)', textAlign:'center', padding:'20px'}}>No sales records in selected period</div>
                  )}
                </div>
              </div>

              {/* Top Revenue Generating Products */}
              <div className="list-card">
                <div className="list-card-header">
                  <h3>💰 Top 5 Revenue Generators</h3>
                </div>
                <div className="list-items">
                  {topRevenueProducts.length > 0 ? (
                    topRevenueProducts.map((p, idx) => (
                      <div className="list-item" key={p.productId}>
                        <div className="list-item-info">
                          <span className={`list-item-rank rank-${idx + 1}`}>{idx + 1}</span>
                          <div className="list-item-details">
                            <span className="list-item-name">{p.productName}</span>
                            <span className="list-item-meta">Product ID: #{p.productId}</span>
                          </div>
                        </div>
                        <div className="list-item-stats">
                          <span className="list-item-value" style={{color: 'var(--accent-light)'}}>₹{p.totalRevenue.toLocaleString('en-IN')}</span>
                          <span className="list-item-subvalue">{p.quantitySold} units sold</span>
                        </div>
                      </div>
                    ))
                  ) : (
                    <div style={{color:'var(--text-muted)', textAlign:'center', padding:'20px'}}>No revenue records in selected period</div>
                  )}
                </div>
              </div>

              {/* Category-Wise Distribution List */}
              <div className="list-card">
                <div className="list-card-header">
                  <h3>📊 Category-Wise Breakdown</h3>
                </div>
                <div className="list-items">
                  {categorySales.length > 0 ? (
                    categorySales.map((c) => {
                      const totalRev = categorySales.reduce((acc, curr) => acc + curr.totalRevenue, 0);
                      const percentage = totalRev > 0 ? ((c.totalRevenue / totalRev) * 100).toFixed(0) : 0;
                      return (
                        <div style={{background:'var(--bg-glass)', border:'1px solid transparent', borderRadius:'var(--radius-md)', padding:'var(--space-sm)'}} key={c.categoryName}>
                          <div style={{display:'flex', justifyContent:'space-between', fontSize:'var(--text-sm)', marginBottom:'var(--space-xs)'}}>
                            <span style={{fontWeight:'600', color:'var(--text-heading)'}}>{c.categoryName}</span>
                            <span style={{color:'var(--primary-light)', fontWeight:'700'}}>₹{c.totalRevenue.toLocaleString('en-IN')} ({percentage}%)</span>
                          </div>
                          <div style={{display:'flex', justifyContent:'space-between', fontSize:'11px', color:'var(--text-muted)', marginBottom:'var(--space-sm)'}}>
                            <span>Qty sold: {c.totalQuantity} items</span>
                          </div>
                          <div className="stock-progress-bar">
                            <div className="stock-progress healthy" style={{width: `${percentage}%`}}></div>
                          </div>
                        </div>
                      );
                    })
                  ) : (
                    <div style={{color:'var(--text-muted)', textAlign:'center', padding:'20px'}}>No category logs found</div>
                  )}
                </div>
              </div>
            </div>

            {/* Low Stock Alerts & Inventory Tracking */}
            <div className="analytics-lists-grid" style={{gridTemplateColumns: '1fr'}}>
              <div className="list-card">
                <div className="list-card-header" style={{display:'flex', justifyContent:'space-between', alignItems:'center'}}>
                  <h3>⚠️ Active Inventory Shortages & Reorder Alerts</h3>
                  <span className="badge-analytics danger">{lowStockAlerts.length} Alerts Active</span>
                </div>
                <div style={{display:'grid', gridTemplateColumns:'repeat(auto-fit, minmax(280px, 1fr))', gap:'var(--space-md)'}}>
                  {lowStockAlerts.length > 0 ? (
                    lowStockAlerts.map(item => {
                      const stockPercent = Math.min((item.currentStock / 20) * 100, 100);
                      const health = item.currentStock === 0 ? 'danger' : 'warning';
                      return (
                        <div style={{background:'rgba(239, 68, 68, 0.03)', border:'1px solid rgba(239, 68, 68, 0.1)', borderRadius:'var(--radius-md)', padding:'var(--space-md)'}} key={item.productId}>
                          <div style={{display:'flex', justifyContent:'space-between', marginBottom:'var(--space-xs)'}}>
                            <strong style={{color:'var(--text-heading)', fontSize:'var(--text-sm)'}}>{item.productName}</strong>
                            <span style={{fontSize:'var(--text-xs)', color:'var(--text-muted)'}}>{item.categoryName}</span>
                          </div>
                          <div style={{display:'flex', justifyContent:'space-between', fontSize:'var(--text-xs)', margin:'10px 0 5px 0'}}>
                            <span>Current Stock: <strong style={{color: item.currentStock === 0 ? 'var(--danger)' : 'var(--warning)'}}>{item.currentStock} units</strong></span>
                            <span>Threshold: {item.threshold}</span>
                          </div>
                          <div className="stock-progress-bar">
                            <div className={`stock-progress ${health}`} style={{width: `${stockPercent}%`}}></div>
                          </div>
                        </div>
                      );
                    })
                  ) : (
                    <div style={{color:'var(--success)', gridColumn:'1/-1', textAlign:'center', padding:'30px', background:'rgba(34,197,94,0.02)', border:'1px dashed rgba(34,197,94,0.1)', borderRadius:'var(--radius-lg)'}}>
                      <i className="far fa-circle-check" style={{fontSize:'24px', marginBottom:'10px'}}></i>
                      <p style={{margin:0, fontWeight:'600'}}>All products are fully stocked! No shortages detected.</p>
                    </div>
                  )}
                </div>
              </div>
            </div>

            {/* Item-Wise Daily Sales Report Table */}
            <div className="report-table-section">
              <div className="table-header-controls">
                <div>
                  <h3>Daily Item-Wise Sales & Profit Ledger</h3>
                  <p style={{color:'var(--text-muted)', fontSize:'var(--text-xs)', margin:'4px 0 0 0'}}>Individual product logs showing turnover costs and margins.</p>
                </div>
                <input 
                  type="text" 
                  className="search-table-input" 
                  placeholder="Search product or category..." 
                  value={tableSearch}
                  onChange={(e) => setTableSearch(e.target.value)}
                />
              </div>

              <div className="analytics-table-wrapper">
                <table className="analytics-table">
                  <thead>
                    <tr>
                      <th>Product</th>
                      <th>Category</th>
                      <th>Qty Sold</th>
                      <th>Unit Price</th>
                      <th>Total Turnover</th>
                      <th>Cost of Goods</th>
                      <th>Net Profit</th>
                      <th>Margin</th>
                    </tr>
                  </thead>
                  <tbody>
                    {filteredSalesRows.length > 0 ? (
                      filteredSalesRows.map(row => {
                        const marginPercent = row.totalRevenue > 0 ? ((row.profit / row.totalRevenue) * 100).toFixed(1) : 0;
                        return (
                          <tr key={row.productId}>
                            <td><strong>{row.productName}</strong><br/><small style={{color:'var(--text-muted)'}}>ID: #{row.productId}</small></td>
                            <td>{row.categoryName}</td>
                            <td>{row.quantitySold} units</td>
                            <td>₹{row.unitPrice.toFixed(2)}</td>
                            <td style={{fontWeight:'700', color:'var(--text-heading)'}}>₹{row.totalRevenue.toFixed(2)}</td>
                            <td style={{color:'var(--text-secondary)'}}>₹{row.costPrice.toFixed(2)}</td>
                            <td style={{fontWeight:'700', color:'var(--primary-light)'}}>₹{row.profit.toFixed(2)}</td>
                            <td style={{fontSize:'var(--text-xs)', color: 'var(--accent-light)'}}>{marginPercent}%</td>
                          </tr>
                        );
                      })
                    ) : (
                      <tr>
                        <td colSpan="8" style={{textAlign:'center', color:'var(--text-muted)', padding:'30px'}}>No products matched the search query or sold in this range.</td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </>
        )}
      </main>

      {/* Floating notification Toast */}
      {toastMessage && (
        <div className="toast-msg">
          <span>{toastMessage}</span>
        </div>
      )}
    </div>
  );
};

export default SalesAnalytics;
