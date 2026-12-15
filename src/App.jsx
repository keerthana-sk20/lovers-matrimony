import React, { useEffect, useMemo, useState } from "react";
import {
  ArrowDown,
  ArrowRight,
  ArrowUpRight,
  BadgeCheck,
  ChevronDown,
  Eye,
  EyeOff,
  Heart,
  HeartHandshake,
  LockKeyhole,
  MapPin,
  Menu,
  MessageCircleHeart,
  Search,
  ShieldCheck,
  Sparkles,
  X,
} from "lucide-react";

const profiles = [
  {
    name: "Ananya",
    age: 27,
    location: "Chennai, Tamil Nadu",
    gender: "Woman",
    interests: ["Travel", "Coffee", "Books"],
    bio: "Collecting little moments, trying new recipes, and always planning the next trip.",
    image: "photo-1534528741775-53994a69daeb",
    color: "#f3d9d4",
    verified: true,
  },
  {
    name: "Arjun",
    age: 29,
    location: "Bengaluru, Karnataka",
    gender: "Man",
    interests: ["Hiking", "Music", "Food"],
    bio: "Weekend trail seeker with a soft spot for live music and really good dosa.",
    image: "photo-1500648767791-00dcc994a43e",
    color: "#e5ded2",
    verified: true,
  },
  {
    name: "Meera",
    age: 26,
    location: "Coimbatore, Tamil Nadu",
    gender: "Woman",
    interests: ["Art", "Yoga", "Travel"],
    bio: "Artist by day, sunset chaser by evening. Looking for a kind, curious soul.",
    image: "photo-1524504388940-b1c1722653e1",
    color: "#eadfe6",
    verified: false,
  },
];

const interests = ["All interests", "Travel", "Coffee", "Books", "Hiking", "Music", "Food", "Art", "Yoga"];

function Brand({ light = false }) {
  return (
    <a className={`brand${light ? " brand-light" : ""}`} href="#home" aria-label="Lovers Matrimony home">
      <span className="brand-mark"><Heart size={20} fill="currentColor" strokeWidth={1.7} /></span>
      <span className="brand-name">lovers<span>matrimony</span></span>
    </a>
  );
}

function App() {
  const [menuOpen, setMenuOpen] = useState(false);
  const [interest, setInterest] = useState("All interests");
  const [age, setAge] = useState("Any age");
  const [gender, setGender] = useState("Any gender");
  const [location, setLocation] = useState("");
  const [activeProfile, setActiveProfile] = useState(null);
  const [notice, setNotice] = useState("");
  const [authMode, setAuthMode] = useState(() => new URLSearchParams(window.location.search).has("token") ? "reset" : "");
  const [authError, setAuthError] = useState("");
  const [authMessage, setAuthMessage] = useState("");
  const [authBusy, setAuthBusy] = useState(false);
  const [authToken, setAuthToken] = useState("");
  const [authUser, setAuthUser] = useState(null);
  const [profileData, setProfileData] = useState(null);
  const [passwordVisible, setPasswordVisible] = useState(false);
  const [liveProfiles, setLiveProfiles] = useState(null);
  const [demoMode, setDemoMode] = useState(false);
  const [profilesLoading, setProfilesLoading] = useState(true);
  const apiBase = import.meta.env.VITE_API_BASE_URL || "";

  useEffect(() => {
    if (!apiBase) {
      setDemoMode(true);
      setProfilesLoading(false);
      return;
    }
    fetch(`${apiBase}/discovery`)
      .then((response) => {
        if (!response.ok) throw new Error("Discovery API is unavailable.");
        return response.json();
      })
      .then((members) => {
        setLiveProfiles(members.map((member) => ({
          ...member,
          name: member.fullName,
          interests: member.interests || [],
          bio: member.bio || "A little story still waiting to be written.",
        })));
        setDemoMode(false);
      })
      .catch(() => setDemoMode(true))
      .finally(() => setProfilesLoading(false));
  }, [apiBase]);

  const allProfiles = demoMode ? profiles : liveProfiles || [];
  const visibleProfiles = useMemo(() => allProfiles.filter((profile) => {
    const matchesInterest = interest === "All interests" || profile.interests.includes(interest);
    const [minAge, maxAge] = age === "Any age" ? [18, 120] : age === "31+" ? [31, 120] : age.split("–").map(Number);
    const matchesAge = profile.age >= minAge && profile.age <= maxAge;
    const matchesGender = gender === "Any gender" || profile.gender === gender;
    const matchesLocation = !location || profile.location?.toLowerCase().includes(location.toLowerCase());
    return matchesInterest && matchesAge && matchesGender && matchesLocation;
  }), [allProfiles, interest, age, gender, location]);

  const showDemoNotice = () => {
    setNotice("These are sample demo profiles. Real connection requests are only available for members returned by the connected API.");
    window.setTimeout(() => setNotice(""), 5000);
  };

  const openAuth = (mode) => {
    setAuthMode(mode);
    setAuthError("");
    setAuthMessage("");
    setPasswordVisible(false);
    closeMenu();
  };

  const submitAuth = async (event) => {
    event.preventDefault();
    setAuthError("");
    setAuthMessage("");
    if (!apiBase) {
      setAuthError("This public preview is demo-only. Connect a deployed backend to enable accounts and profile editing.");
      return;
    }
    const form = new FormData(event.currentTarget);
    const email = String(form.get("email") || "");
    setAuthBusy(true);
    try {
      let endpoint = "/auth/login";
      let body = { email, password: String(form.get("password") || "") };
      if (authMode === "profile") {
        endpoint = "/users/me";
        const interests = String(form.get("interests") || "").split(",").map((item) => item.trim()).filter(Boolean);
        body = {
          location: form.get("location"),
          profilePictureUrl: profileData?.profilePictureUrl || null,
          bio: form.get("bio") || "",
          interests,
          relationshipIntent: form.get("relationshipIntent"),
          profileVisible: form.get("profileVisible") === "on",
        };
        const response = await fetch(`${apiBase}${endpoint}`, {
          method: "PUT",
          headers: { "Content-Type": "application/json", Authorization: `Bearer ${authToken}` },
          body: JSON.stringify(body),
        });
        const result = await response.json().catch(() => ({}));
        if (!response.ok) throw new Error(result.error || "Could not save your profile.");
        const image = form.get("profilePicture");
        if (image?.size) {
          const imageData = new FormData();
          imageData.append("file", image);
          const uploadResponse = await fetch(`${apiBase}/users/me/profile-picture`, {
            method: "POST",
            headers: { Authorization: `Bearer ${authToken}` },
            body: imageData,
          });
          const uploaded = await uploadResponse.json().catch(() => ({}));
          if (!uploadResponse.ok) throw new Error(uploaded.error || "Profile saved, but the photo could not be uploaded.");
          setProfileData(uploaded);
        } else {
          setProfileData(result);
        }
        setAuthMode("");
        setNotice("Your profile has been updated.");
        window.setTimeout(() => setNotice(""), 5000);
        return;
      } else if (authMode === "register") {
        const password = String(form.get("password") || "");
        if (password !== form.get("confirmPassword")) throw new Error("Your passwords don’t match yet.");
        const birthDate = new Date(`${form.get("dateOfBirth")}T00:00:00`);
        const adultDate = new Date();
        adultDate.setFullYear(adultDate.getFullYear() - 18);
        if (!form.get("dateOfBirth") || birthDate > adultDate) throw new Error("You must be at least 18 to join Lovers Matrimony.");
        endpoint = "/auth/register";
        body = {
          fullName: form.get("fullName"),
          dateOfBirth: form.get("dateOfBirth"),
          gender: form.get("gender"),
          email,
          password,
          location: form.get("location"),
          profilePictureUrl: form.get("profilePictureUrl") || null,
          relationshipIntent: form.get("relationshipIntent"),
          acceptedTerms: form.get("acceptedTerms") === "on",
        };
        if (!body.acceptedTerms) throw new Error("Please accept the terms to create an account.");
      } else if (authMode === "forgot") {
        endpoint = "/auth/forgot-password";
        body = { email };
      } else if (authMode === "reset") {
        const password = String(form.get("password") || "");
        if (password !== form.get("confirmPassword")) throw new Error("Your passwords don’t match yet.");
        endpoint = "/auth/reset-password";
        body = { token: new URLSearchParams(window.location.search).get("token"), newPassword: password };
      }
      const response = await fetch(`${apiBase}${endpoint}`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body),
      });
      const result = await response.json().catch(() => ({}));
      if (!response.ok) throw new Error(result.error || "We couldn’t complete that request. Please try again.");
      if (authMode === "login") {
        setAuthToken(result.accessToken);
        setAuthUser(result.user);
        setAuthMode("");
        setNotice(`Welcome, ${result.user.fullName}. You’re signed in.`);
        window.setTimeout(() => setNotice(""), 5000);
      } else {
        setAuthMessage(result.message || "If the address can be used, we’ll send the next steps.");
      }
    } catch (error) {
      setAuthError(error.message || "Could not reach the API. Check that the backend is running.");
    } finally {
      setAuthBusy(false);
    }
  };

  const openProfile = async () => {
    if (!authToken) {
      openAuth("login");
      return;
    }
    if (!apiBase) {
      setNotice("Connect a deployed backend to load and update account profiles.");
      window.setTimeout(() => setNotice(""), 5000);
      return;
    }
    setAuthError("");
    setAuthMessage("");
    setAuthBusy(true);
    try {
      const response = await fetch(`${apiBase}/users/me`, { headers: { Authorization: `Bearer ${authToken}` } });
      const result = await response.json().catch(() => ({}));
      if (!response.ok) throw new Error(result.error || "Could not load your profile.");
      setProfileData(result);
      setAuthMode("profile");
      closeMenu();
    } catch (error) {
      setNotice(error.message || "Could not load your profile.");
      window.setTimeout(() => setNotice(""), 5000);
    } finally {
      setAuthBusy(false);
    }
  };

  const sendInterest = async (profile) => {
    if (!authToken) {
      setActiveProfile(null);
      openAuth("login");
      return;
    }
    if (!apiBase || !profile.id) {
      setActiveProfile(null);
      setNotice("This public preview uses sample profiles. Connect a backend to send real connection requests.");
      window.setTimeout(() => setNotice(""), 5000);
      return;
    }
    try {
      const response = await fetch(`${apiBase}/connections/${encodeURIComponent(profile.id)}`, {
        method: "POST",
        headers: { Authorization: `Bearer ${authToken}` },
      });
      const result = await response.json().catch(() => ({}));
      if (!response.ok) throw new Error(result.error || "Could not send your connection request.");
      setActiveProfile(null);
      setNotice("Your connection request has been sent.");
      window.setTimeout(() => setNotice(""), 5000);
    } catch (error) {
      setNotice(error.message);
      window.setTimeout(() => setNotice(""), 5000);
    }
  };

  const closeMenu = () => setMenuOpen(false);

  return (
    <main>
      <div className="demo-strip"><Sparkles size={14} /> Demo preview · Sample profiles only · For adults 18+</div>
      <header className="site-header" id="home">
        <div className="header-inner">
          <Brand />
          <button className="mobile-menu" aria-label={menuOpen ? "Close menu" : "Open menu"} aria-expanded={menuOpen} onClick={() => setMenuOpen(!menuOpen)}>
            {menuOpen ? <X size={21} /> : <Menu size={21} />}
          </button>
          <nav className={menuOpen ? "nav-links nav-open" : "nav-links"} aria-label="Main navigation">
            <a className="nav-active" href="#home" onClick={closeMenu}>Home</a>
            <a href="#about" onClick={closeMenu}>About</a>
            <a href="#discover" onClick={closeMenu}>Discover</a>
            <a href="#how-it-works" onClick={closeMenu}>How it works</a>
            {authUser && <div className="mobile-auth-nav"><button onClick={openProfile}>My profile</button><button onClick={() => { setAuthUser(null); setAuthToken(""); setProfileData(null); closeMenu(); }}>Log out</button></div>}
          </nav>
          <div className="header-actions">
            {authUser ? <><button className="login-link" onClick={openProfile}>My profile</button><button className="login-link" onClick={() => { setAuthUser(null); setAuthToken(""); setProfileData(null); }}>Log out</button></> : <button className="login-link" onClick={() => openAuth("login")}>Log in</button>}
            <button className="button button-small button-dark" onClick={() => authUser ? document.getElementById("discover")?.scrollIntoView({ behavior: "smooth" }) : openAuth("register")}>{authUser ? "Discover people" : "Create account"} <ArrowUpRight size={15} /></button>
          </div>
        </div>
      </header>

      <section className="hero" aria-labelledby="hero-title">
        <div className="hero-copy">
          <div className="eyebrow"><span className="eyebrow-line" /> A LITTLE MORE HEART, A LOT MORE YOU</div>
          <h1 id="hero-title">Find your person.<br />Find your <span>happiness.</span></h1>
          <p className="hero-subtitle">Meet genuine people and build meaningful connections, one thoughtful hello at a time.</p>
          <div className="hero-buttons">
            <button className="button button-primary" onClick={() => openAuth("register")}>Join for free <ArrowRight size={17} /></button>
            <a className="button button-outline" href="#discover">Explore people <ArrowDown size={16} /></a>
          </div>
          <div className="hero-note">
            <div className="avatar-stack" aria-hidden="true">
              <img src="https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=64&h=64&fit=crop&crop=faces" alt="" />
              <img src="https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=64&h=64&fit=crop&crop=faces" alt="" />
              <img src="https://images.unsplash.com/photo-1524504388940-b1c1722653e1?w=64&h=64&fit=crop&crop=faces" alt="" />
            </div>
            <span>A space for <strong>real connection</strong><br />and relationships that feel like you.</span>
          </div>
        </div>
        <div className="hero-visual">
          <div className="hero-image-wrap">
            <img className="hero-image" src="https://images.unsplash.com/photo-1516589178581-6cd7833ae3b2?w=1100&h=1200&fit=crop&crop=faces" alt="A couple sharing a joyful moment together" />
            <div className="image-wash" />
          </div>
          <div className="floating-note note-top"><span className="note-icon"><Heart size={17} fill="currentColor" /></span><span><strong>Made for meaningful</strong><br />connections</span></div>
          <div className="floating-note note-bottom"><span className="online-dot" /><span><strong>Start with a hello</strong><br />The rest is your story.</span></div>
          <div className="hero-stamp"><span>two hearts</span><Heart size={22} fill="currentColor" /><span>one connection</span></div>
          <div className="hero-doodle" aria-hidden="true">✳</div>
        </div>
        <a className="scroll-cue" href="#how-it-works"><span>Scroll to discover</span><ArrowDown size={15} /></a>
      </section>

      <section className="values-band" id="about">
        <div className="value-item"><span className="value-icon"><ShieldCheck size={19} /></span><span><strong>Safety comes first</strong><small>Your comfort matters, always</small></span></div>
        <div className="value-item"><span className="value-icon"><HeartHandshake size={19} /></span><span><strong>Real intention, real people</strong><small>For genuine connections</small></span></div>
        <div className="value-item"><span className="value-icon"><LockKeyhole size={19} /></span><span><strong>Your story is yours</strong><small>Privacy by design</small></span></div>
      </section>

      <section className="section how-section" id="how-it-works">
        <div className="section-heading">
          <div><div className="eyebrow"><span className="eyebrow-line" /> SIMPLE BY HEART</div><h2>Good things begin<br />with <span>a hello.</span></h2></div>
          <p>No complicated playbook. Just a little openness, a thoughtful introduction, and the space to see where it goes.</p>
        </div>
        <div className="steps-grid">
          <article className="step-card"><div className="step-top"><span className="step-number">01</span><span className="step-icon"><Sparkles size={21} /></span></div><h3>Show up as you</h3><p>Share the things you love and what you hope to find. Your story deserves to be told your way.</p><span className="step-underline" /></article>
          <article className="step-card step-featured"><div className="step-top"><span className="step-number">02</span><span className="step-icon"><Search size={21} /></span></div><h3>Find your kind of person</h3><p>Explore thoughtful profiles and discover people whose little things might feel like your big things.</p><span className="step-underline" /></article>
          <article className="step-card"><div className="step-top"><span className="step-number">03</span><span className="step-icon"><MessageCircleHeart size={21} /></span></div><h3>Let connection grow</h3><p>Start with a hello. Get to know each other at your own pace, with care and intention.</p><span className="step-underline" /></article>
        </div>
      </section>

      <section className="promise-section">
        <div className="promise-image">
          <img src="https://images.unsplash.com/photo-1522673607200-164d1b6ce486?w=1100&h=1050&fit=crop&crop=faces" alt="Couple walking together at golden hour" loading="lazy" />
          <div className="photo-caption"><Heart size={15} fill="currentColor" /> Your kind of love. Your own timeline.</div>
        </div>
        <div className="promise-copy">
          <div className="eyebrow"><span className="eyebrow-line" /> NOT JUST ANOTHER DATING APP</div>
          <h2>Because real love<br />feels <span>like being seen.</span></h2>
          <p>We believe the best connections start with honesty, kindness, and a little curiosity. This is a place to be intentional without losing the joy of getting to know someone.</p>
          <ul className="promise-list">
            <li><span><BadgeCheck size={17} /></span>Profiles built around who you really are</li>
            <li><span><BadgeCheck size={17} /></span>Thoughtful discovery, at your own pace</li>
            <li><span><BadgeCheck size={17} /></span>Your privacy and boundaries come first</li>
          </ul>
          <a className="text-link" href="#discover">Get to know us <ArrowRight size={16} /></a>
        </div>
      </section>

      <section className="section discover-section" id="discover">
        <div className="section-heading discover-heading">
          <div><div className="eyebrow"><span className="eyebrow-line" /> A FEW STORIES TO START</div><h2>Someone lovely<br />might be <span>just here.</span></h2></div>
          <div className="discover-intro"><p>Get a little glimpse of the people and possibilities waiting to be discovered.</p>{demoMode && <span className="sample-label"><span /> Sample profiles · Demo only</span>}</div>
        </div>
        <div className="filter-bar">
          <label className="filter-control"><span>Age</span><select value={age} onChange={(event) => setAge(event.target.value)} aria-label="Filter by age"><option>Any age</option><option>18–24</option><option>25–27</option><option>28–30</option><option>31+</option></select><ChevronDown size={14} /></label>
          <label className="filter-control"><span>Gender</span><select value={gender} onChange={(event) => setGender(event.target.value)} aria-label="Filter by gender"><option>Any gender</option><option>Woman</option><option>Man</option><option>Non-binary</option><option>Prefer not to say</option></select><ChevronDown size={14} /></label>
          <label className="filter-control interests-filter"><span>Interests</span><select value={interest} onChange={(event) => setInterest(event.target.value)} aria-label="Filter by interest">{interests.map((item) => <option key={item}>{item}</option>)}</select><ChevronDown size={14} /></label>
          <label className="filter-location"><MapPin size={14} /><input value={location} onChange={(event) => setLocation(event.target.value)} placeholder="Location" aria-label="Filter by location" /></label>
          <span className="filter-count">{visibleProfiles.length} profiles to explore</span>
        </div>
        <div className="profile-grid">
          {visibleProfiles.map((profile) => (
            <article className="profile-card" key={profile.name}>
              <button className="profile-photo-button" onClick={() => setActiveProfile(profile)} aria-label={`View ${profile.name}'s profile`}>
                {profile.image ? <img className="profile-photo" src={`https://images.unsplash.com/${profile.image}?w=700&h=820&fit=crop&crop=faces`} alt={`${profile.name}, ${profile.age}`} loading="lazy" /> : profile.profilePictureUrl ? <img className="profile-photo" src={profile.profilePictureUrl} alt={`${profile.name}, ${profile.age}`} loading="lazy" /> : <span className="profile-placeholder" aria-hidden="true">{profile.name?.charAt(0)}</span>}
                <span className="profile-badge"><span /> Open to a hello</span>
              </button>
              <div className="profile-info">
                <div className="profile-name-row"><h3>{profile.name}, {profile.age}</h3>{profile.verified && <span className="verified-icon" title="Demo profile"><BadgeCheck size={17} /></span>}</div>
                <p className="profile-location"><MapPin size={14} />{profile.location}</p>
                <p className="profile-bio">{profile.bio}</p>
                <div className="interest-tags">{profile.interests.map((tag) => <span key={tag}>{tag}</span>)}</div>
                <button className="profile-link" onClick={() => setActiveProfile(profile)}>Get to know {profile.name} <ArrowUpRight size={15} /></button>
              </div>
            </article>
          ))}
          {profilesLoading && <div className="empty-profiles">Finding people to discover…</div>}
          {!profilesLoading && visibleProfiles.length === 0 && <div className="empty-profiles">No profiles match those filters yet. Try another interest.</div>}
        </div>
        {demoMode && <div className="demo-disclaimer"><LockKeyhole size={15} /><span>These are sample profiles for preview only. No real members or connections are shown.</span></div>}
      </section>

      <section className="quote-section">
        <div className="quote-heart"><Heart size={30} fill="currentColor" /></div>
        <div className="eyebrow"><span className="eyebrow-line" /> A LITTLE REMINDER</div>
        <blockquote>“The right connection doesn’t ask you to be someone else. It feels like coming home to yourself.”</blockquote>
        <p>Here’s to finding the kind of connection that feels like you.</p>
        <div className="quote-dots"><span /><span /><span /></div>
      </section>

      <section className="closing-cta">
        <div className="closing-heart heart-one"><Heart size={25} /></div><div className="closing-heart heart-two"><Heart size={16} /></div>
        <div className="eyebrow"><span className="eyebrow-line" /> YOUR STORY STARTS HERE</div>
        <h2>Two hearts. One connection.<br /><span>Endless possibilities.</span></h2>
        <p>Come as you are. There’s room for your story here.</p>
        <button className="button button-primary" onClick={() => openAuth("register")}>Join Lovers Matrimony <ArrowRight size={17} /></button>
      </section>

      <footer className="site-footer">
        <div className="footer-main">
          <div className="footer-brand"><Brand light /><p>A little more heart, a lot more you.<br />Here’s to meaningful connections.</p><div className="footer-ceo">Founder &amp; CEO · <strong>Subasri M.</strong></div></div>
          <div className="footer-links"><div><h4>Explore</h4><a href="#about">Our story</a><a href="#how-it-works">How it works</a><a href="#discover">Discover people</a></div><div><h4>Say hello</h4><a href="mailto:?subject=Enquiry%20for%20Subasri%20M.%20%E2%80%94%20Lovers%20Matrimony">Contact Subasri M.</a><a href="#privacy">Privacy overview</a><a href="#terms">Terms overview</a></div></div>
        </div>
        <div className="footer-policies">
          <details id="privacy"><summary>Privacy overview · Demo preview</summary><p>This website’s sample preview does not save registration details. If you connect a live API, profile data is stored by that API. The production operator must publish a complete, reviewed privacy policy before collecting real member information.</p></details>
          <details id="terms"><summary>Terms overview · Demo preview</summary><p>This preview is for adults 18 and over. Sample members are fictional demo profiles; no real connection requests are sent from the public demo. A complete, reviewed set of terms is required before launching live member accounts.</p></details>
        </div>
        <div className="footer-bottom"><span>© 2026 Lovers Matrimony · Made with <Heart size={12} fill="currentColor" /> and intention.</span><span className="adult-note">A welcoming space for adults 18+</span></div>
      </footer>

      {activeProfile && (
        <div className="modal-backdrop" role="presentation" onClick={() => setActiveProfile(null)}>
          <section className="profile-modal" role="dialog" aria-modal="true" aria-labelledby="modal-name" onClick={(event) => event.stopPropagation()}>
            <button className="modal-close" onClick={() => setActiveProfile(null)} aria-label="Close profile"><X size={19} /></button>
            {activeProfile.image ? <img src={`https://images.unsplash.com/${activeProfile.image}?w=800&h=800&fit=crop&crop=faces`} alt="" /> : activeProfile.profilePictureUrl ? <img src={activeProfile.profilePictureUrl} alt="" /> : <div className="profile-placeholder modal-placeholder" aria-hidden="true">{activeProfile.name?.charAt(0)}</div>}
            <div className="modal-profile-info">{demoMode && <span className="sample-label"><span /> Sample profile · Demo only</span>}<h2 id="modal-name">{activeProfile.name}, {activeProfile.age}</h2><p className="profile-location"><MapPin size={14} />{activeProfile.location}</p><p>{activeProfile.bio}</p><div className="interest-tags">{activeProfile.interests.map((tag) => <span key={tag}>{tag}</span>)}</div><button className="button button-primary modal-cta" onClick={() => sendInterest(activeProfile)}>Send a hello <Heart size={16} /></button></div>
          </section>
        </div>
      )}
      {authMode && (
        <div className="modal-backdrop" role="presentation" onClick={() => setAuthMode("")}>
          <section className="auth-modal" role="dialog" aria-modal="true" aria-labelledby="auth-title" onClick={(event) => event.stopPropagation()}>
            <button className="modal-close" onClick={() => setAuthMode("")} aria-label="Close form"><X size={19} /></button>
            <div className="auth-brand"><span className="brand-mark"><Heart size={18} fill="currentColor" /></span><span className="eyebrow"><span className="eyebrow-line" /> A LITTLE MORE HEART</span></div>
            <h2 id="auth-title">{authMode === "register" ? "Your story starts here." : authMode === "forgot" ? "Let’s get you back in." : authMode === "reset" ? "Choose a new password." : authMode === "profile" ? "Make your profile you." : "Welcome back."}</h2>
            <p className="auth-intro">{authMode === "register" ? "Create your account and take the first step toward a meaningful connection." : authMode === "forgot" ? "Enter the email linked to your account and we’ll send password reset instructions." : authMode === "reset" ? "Choose a new password for your Lovers Matrimony account." : authMode === "profile" ? "Share a little more about yourself and manage who can discover your profile." : "Sign in to pick up where your story left off."}</p>
            <form className="auth-form" onSubmit={submitAuth}>
              {authMode === "profile" && <>
                <label>Location<input name="location" required maxLength="120" defaultValue={profileData?.location || ""} /></label>
                <label>Short bio<textarea name="bio" maxLength="500" rows="3" defaultValue={profileData?.bio || ""} placeholder="A little about you…" /></label>
                <label>Hobbies and interests<input name="interests" maxLength="1200" defaultValue={profileData?.interests?.join(", ") || ""} placeholder="Travel, music, cooking" /></label>
                <label>Relationship intent<select name="relationshipIntent" required defaultValue={profileData?.relationshipIntent || ""}><option value="" disabled>What are you looking for?</option><option>Long-term relationship</option><option>Marriage</option><option>Meaningful connection</option><option>Still figuring it out</option></select></label>
                <label>Profile picture <span className="optional-label">JPEG or PNG · max 5 MB</span><input name="profilePicture" type="file" accept="image/jpeg,image/png" /></label>
                <label className="terms-check"><input name="profileVisible" type="checkbox" defaultChecked={profileData?.profileVisible ?? true} /><span>Let eligible members discover my profile.</span></label>
              </>}
              {authMode === "register" && <>
                <label>Full name<input name="fullName" autoComplete="name" required maxLength="100" placeholder="Your full name" /></label>
                <div className="auth-form-row">
                  <label>Date of birth<input name="dateOfBirth" type="date" required max={new Date(new Date().setFullYear(new Date().getFullYear() - 18)).toISOString().slice(0, 10)} /></label>
                  <label>Gender<select name="gender" required defaultValue=""><option value="" disabled>Select one</option><option>Woman</option><option>Man</option><option>Non-binary</option><option>Prefer not to say</option></select></label>
                </div>
              </>}
              {authMode !== "reset" && authMode !== "profile" && <label>Email address<input name="email" type="email" autoComplete="email" required maxLength="254" placeholder="you@example.com" /></label>}
              {authMode !== "forgot" && authMode !== "profile" && <label>{authMode === "reset" ? "New password" : "Password"}<span className="password-input-wrap"><input name="password" type={passwordVisible ? "text" : "password"} autoComplete={authMode === "register" || authMode === "reset" ? "new-password" : "current-password"} required minLength="12" maxLength="72" placeholder="At least 12 characters" /><button type="button" className="password-toggle" aria-label={passwordVisible ? "Hide password" : "Show password"} onClick={() => setPasswordVisible(!passwordVisible)}>{passwordVisible ? <EyeOff size={16} /> : <Eye size={16} />}</button></span></label>}
              {(authMode === "reset" || authMode === "register") && <label>{authMode === "reset" ? "Confirm new password" : "Confirm password"}<span className="password-input-wrap"><input name="confirmPassword" type={passwordVisible ? "text" : "password"} autoComplete="new-password" required minLength="12" maxLength="72" placeholder="Enter your password again" /><button type="button" className="password-toggle" aria-label={passwordVisible ? "Hide password" : "Show password"} onClick={() => setPasswordVisible(!passwordVisible)}>{passwordVisible ? <EyeOff size={16} /> : <Eye size={16} />}</button></span></label>}
              {authMode === "register" && <>
                <label>Location<input name="location" autoComplete="address-level2" required maxLength="120" placeholder="City, country" /></label>
                <label>Profile picture URL <span className="optional-label">Optional</span><input name="profilePictureUrl" type="url" maxLength="2048" placeholder="https://…" /></label>
                <label>Relationship intent<select name="relationshipIntent" required defaultValue=""><option value="" disabled>What are you looking for?</option><option>Long-term relationship</option><option>Marriage</option><option>Meaningful connection</option><option>Still figuring it out</option></select></label>
                <label className="terms-check"><input name="acceptedTerms" type="checkbox" required /><span>I agree to the Terms &amp; Conditions and confirm I’m 18 or older.</span></label>
              </>}
              {authError && <p className="auth-error" role="alert">{authError}</p>}
              {authMessage && <p className="auth-success" role="status">{authMessage} Check your email, or the backend console in local demo mode.</p>}
              <button className="button button-primary auth-submit" type="submit" disabled={authBusy}>{authBusy ? "One moment…" : authMode === "register" ? "Create my account" : authMode === "forgot" ? "Send reset instructions" : authMode === "reset" ? "Update password" : authMode === "profile" ? "Save profile" : "Log in"} <ArrowRight size={16} /></button>
            </form>
            <div className="auth-extra">{authMode === "login" && <button onClick={() => openAuth("forgot")}>Forgot password?</button>}{(authMode === "login" || authMode === "forgot") && <p>New to Lovers Matrimony? <button onClick={() => openAuth("register")}>Create an account</button></p>}{authMode === "register" && <p>Already have an account? <button onClick={() => openAuth("login")}>Log in</button></p>}</div>
          </section>
        </div>
      )}
      {notice && <div className="notice-toast" role="status"><LockKeyhole size={17} /><span>{notice}</span><button aria-label="Dismiss message" onClick={() => setNotice("")}><X size={16} /></button></div>}
    </main>
  );
}

export default App;
