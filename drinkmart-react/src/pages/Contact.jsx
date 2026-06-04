import { useState } from 'react';

const Contact = () => {
  const [sent, setSent] = useState(false);

  const handleSubmit = (e) => {
    e.preventDefault();
    setSent(true);
    setTimeout(() => setSent(false), 3000);
  };

  return (
    <main style={{paddingTop: 'var(--header-height)'}}>
      <div className="about-hero">
        <div className="container">
          <h1>Contact <span className="text-gradient">Us</span></h1>
          <p>Have a question or feedback? We'd love to hear from you.</p>
        </div>
      </div>
      <section className="section">
        <div className="container">
          <div className="contact-grid">
            <div className="contact-info-list">
              <div className="contact-info-item">
                <div className="ci-icon"><i className="fas fa-map-marker-alt"></i></div>
                <div><h4>Our Address</h4><p>123 Green Valley Road, Sector 45, Noida</p></div>
              </div>
              <div className="contact-info-item">
                <div className="ci-icon"><i className="fas fa-phone"></i></div>
                <div><h4>Phone</h4><p>+91 98765 43210</p></div>
              </div>
              <div className="contact-info-item">
                <div className="ci-icon"><i className="fas fa-envelope"></i></div>
                <div><h4>Email</h4><p>support@drinkmart.com</p></div>
              </div>
            </div>
            <div className="contact-form glass-card">
              <h3>Send us a Message</h3>
              <form onSubmit={handleSubmit}>
                <div className="form-group"><label className="form-label">Full Name</label><input className="form-input" type="text" placeholder="Your name" required /></div>
                <div className="form-group"><label className="form-label">Email</label><input className="form-input" type="email" placeholder="Your email" required /></div>
                <div className="form-group"><label className="form-label">Message</label><textarea className="form-input" rows="5" placeholder="Your message..." required></textarea></div>
                <button type="submit" className={`btn btn-lg ${sent ? 'btn-success' : 'btn-primary'}`} style={{width:'100%'}}>
                  {sent ? <><i className="fas fa-check"></i> Sent!</> : <><i className="fas fa-paper-plane"></i> Send Message</>}
                </button>
              </form>
            </div>
          </div>
        </div>
      </section>
    </main>
  );
};

export default Contact;
