import React from 'react';
import ReactDOM from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';
import { AuthProvider } from './context/AuthContext';
import { LanguageProvider } from './context/LanguageContext';
import ErrorBoundary from './components/ErrorBoundary';
import App from './App';
import './styles/global.css';

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <BrowserRouter>
      <LanguageProvider>
        <AuthProvider>
          <ErrorBoundary>
            <App />
          </ErrorBoundary>
          <Toaster
            position="top-right"
            toastOptions={{
              duration: 3500,
              style: {
                background: '#1c261c',
                color: '#f0fdf4',
                border: '1px solid rgba(34,197,94,0.2)',
                borderRadius: '10px',
                fontSize: '0.875rem',
              },
              success: { iconTheme: { primary: '#22c55e', secondary: '#0a0f0a' } },
              error: { iconTheme: { primary: '#ef4444', secondary: '#0a0f0a' } },
            }}
          />
        </AuthProvider>
      </LanguageProvider> {/* <--- THIS IS THE FIX! I added the missing closing tag */}
    </BrowserRouter>
  </React.StrictMode>
);