import React from 'react';
import { AlertCircle, RefreshCw, Home } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

class ErrorBoundary extends React.Component {
  constructor(props) {
    super(props);
    this.state = {
      hasError: false,
      error: null,
      errorInfo: null,
      errorCount: 0,
    };
  }

  static getDerivedStateFromError(error) {
    return { hasError: true };
  }

  componentDidCatch(error, errorInfo) {
    // Log error to console in development
    console.error('Error caught by boundary:', error, errorInfo);

    // Update state
    this.setState((prevState) => ({
      error,
      errorInfo,
      errorCount: prevState.errorCount + 1,
    }));

    // Optional: Log to error reporting service
    if (process.env.NODE_ENV === 'production') {
      // logErrorToService(error, errorInfo);
    }
  }

  handleReset = () => {
    this.setState({
      hasError: false,
      error: null,
      errorInfo: null,
    });
  };

  render() {
    if (this.state.hasError) {
      const isDev = process.env.NODE_ENV === 'development';
      const isRecurring = this.state.errorCount > 2;

      return (
        <div className="error-boundary" role="alert">
          <div className="error-container">
            <AlertCircle size={48} className="error-icon" />
            
            <h1 className="error-title">
              {isRecurring ? 'Persistent Error' : 'Something went wrong'}
            </h1>
            
            <p className="error-message">
              {isRecurring
                ? 'We encountered a persistent error. Please try refreshing the page.'
                : 'An unexpected error occurred. Try refreshing or going back home.'}
            </p>

            {isDev && this.state.error && (
              <details className="error-details">
                <summary>Error Details (Development Only)</summary>
                <pre className="error-stack">
                  {this.state.error.toString()}
                  {'\n'}
                  {this.state.errorInfo?.componentStack}
                </pre>
              </details>
            )}

            <div className="error-actions">
              <button
                onClick={this.handleReset}
                className="btn btn-primary"
                aria-label="Try again"
              >
                <RefreshCw size={16} />
                Try Again
              </button>
              
              <a href="/" className="btn btn-secondary" aria-label="Go to home">
                <Home size={16} />
                Go Home
              </a>
            </div>

            {this.state.errorCount > 1 && (
              <p className="error-hint">
                (Error occurred {this.state.errorCount} times)
              </p>
            )}
          </div>
        </div>
      );
    }

    return this.props.children;
  }
}

export default ErrorBoundary;
