import { createContext, useContext, useState } from 'react';

const translations = {
  EN: {
    // Common
    appName: 'Auro Box',
    tagline: 'Eat Fresh. Live Healthy.',

    // Auth Pages
    login: 'Sign In',
    register: 'Create Account',
    email: 'Email',
    password: 'Password',
    confirmPassword: 'Confirm Password',
    firstName: 'First Name',
    lastName: 'Last Name',
    phone: 'Phone Number',
    loginDesc: 'Sign in to your account',
    registerDesc: 'Join Auro Box — Fresh Starts Here',
    alreadyAccount: 'Already have an account?',
    noAccount: "Don't have an account?",
    loginBtn: 'Sign In',
    registerBtn: 'Create Account',

    // Footer
    contactUs: 'Contact Us',
    phoneNo: '+91 99999 99999',
    email_label: 'support@aurobox.in',
    address_label: 'Chennai, Tamil Nadu, India',
    whatsapp_label: 'WhatsApp Us',
    followUs: 'Quick Links',
    aboutUs: 'About Us',
    privacyPolicy: 'Privacy Policy',
    termsConditions: 'Terms & Conditions',

    // Promotion Points
    promotion1: '100% Fresh & Natural',
    promotion1Desc: 'Sourced directly from farms — no preservatives, no compromise.',
    promotion2: 'Morning Delivery',
    promotion2Desc: 'Fresh produce arrives every morning before you start your day.',
    promotion3: 'Affordable Price',
    promotion3Desc: 'Rs.25 to Rs.120 — Auro Box fits every budget. Order via WhatsApp.',

    // Dashboard
    dashboard: 'Dashboard',
    mySubscriptions: 'My Subscriptions',
    profile: 'Profile',
    logout: 'Logout',
  },
  TA: {
    // Common
    appName: 'ஆரோ பாக்ஸ்',
    tagline: 'சாப்பிடு புதிதாக. வாழு ஆரோக்கியமாக.',

    // Auth Pages
    login: 'உள்நுழைக',
    register: 'கணக்கு உருவாக்கவும்',
    email: 'மின்னஞ்சல்',
    password: 'கடவுச்சொல்',
    confirmPassword: 'கடவுச்சொல்லை உறுதிப்படுத்தவும்',
    firstName: 'முதல் பெயர்',
    lastName: 'கடைசி பெயர்',
    phone: 'ஃபோன் எண்',
    loginDesc: 'உங்கள் கணக்கில் உள்நுழைக',
    registerDesc: 'ஆரோ பாக்ஸ் குடும்பத்தில் சேருங்கள் — புதுமை இங்கே தொடங்குகிறது',
    alreadyAccount: 'ஏற்கனவே கணக்கு உள்ளதா?',
    noAccount: 'கணக்கு இல்லையா?',
    loginBtn: 'உள்நுழைக',
    registerBtn: 'கணக்கு உருவாக்கவும்',

    // Footer
    contactUs: 'தொடர்பு கொள்ளுங்கள்',
    phoneNo: '+91 99999 99999',
    email_label: 'support@aurobox.in',
    address_label: 'சென்னை, தமிழ்நாடு, இந்தியா',
    whatsapp_label: 'WhatsApp செய்யுங்கள்',
    followUs: 'விரைவு இணைப்புகள்',
    aboutUs: 'எங்களைப் பற்றி',
    privacyPolicy: 'தனியுரிமை கொள்கை',
    termsConditions: 'நிபந்தனைகள் மற்றும் விதிமுறைகள்',

    // Promotion Points
    promotion1: '100% புதிய & இயற்கை',
    promotion1Desc: 'நேரடி விவசாய பண்ணைகளிலிருந்து — பூச்சிக்கொல்லி இல்லாத, எந்த சமரசமும் இல்லை.',
    promotion2: 'காலை டெலிவரி',
    promotion2Desc: 'நீங்கள் விழிப்படைவதற்கு முன்பே உங்கள் வாசலில் புதிதாக வந்திருக்கும்.',
    promotion3: 'மலிவான விலை',
    promotion3Desc: 'ரூ.25 முதல் ரூ.120 வரை — அனைவருக்கும் ஆரோக்கியம் கட்டுப்படியாகும்.',

    // Dashboard
    dashboard: 'டாஷ்போர்ட்',
    mySubscriptions: 'என் சந்தாக்கள்',
    profile: 'சுயவிவரம்',
    logout: 'வெளியேறு',
  }
};

const LanguageContext = createContext();

export const LanguageProvider = ({ children }) => {
  const [language, setLanguage] = useState('EN');

  const t = (key) => {
    return translations[language][key] || translations['EN'][key] || key;
  };

  const toggleLanguage = () => {
    setLanguage(lang => lang === 'EN' ? 'TA' : 'EN');
  };

  return (
    <LanguageContext.Provider value={{ language, t, toggleLanguage }}>
      {children}
    </LanguageContext.Provider>
  );
};

export const useLanguage = () => {
  const context = useContext(LanguageContext);
  if (!context) {
    throw new Error('useLanguage must be used within LanguageProvider');
  }
  return context;
};
