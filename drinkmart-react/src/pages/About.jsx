const About = () => {
  return (
    <main style={{paddingTop: 'var(--header-height)'}}>
      <div className="about-hero">
        <div className="container">
          <h1>About <span className="text-gradient">DrinkMart</span></h1>
          <p>We are Noida's premium cold drinks and snacks destination.</p>
        </div>
      </div>
      <section className="section">
        <div className="container">
          <div className="about-grid">
            <div className="glass-card about-card">
              <div className="ab-icon">🎯</div>
              <h3>Our Mission</h3>
              <p>To bring the finest cold drinks and snacks to every doorstep.</p>
            </div>
            <div className="glass-card about-card">
              <div className="ab-icon">🚀</div>
              <h3>Fast Delivery</h3>
              <p>We guarantee delivery within 30 minutes across Noida.</p>
            </div>
            <div className="glass-card about-card">
              <div className="ab-icon">✅</div>
              <h3>100% Genuine</h3>
              <p>Every product is sourced directly from authorized distributors.</p>
            </div>
          </div>
        </div>
      </section>
    </main>
  );
};

export default About;
