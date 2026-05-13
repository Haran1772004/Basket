import { reportApi } from '../../api/services';
import { FileSpreadsheet, Download, Clock, AlertTriangle } from 'lucide-react';
import toast from 'react-hot-toast';
import { useState } from 'react';

export default function AdminReportsPage() {
  const [downloading, setDownloading] = useState(false);

  const handleDownload = async () => {
    setDownloading(true);
    try {
      const response = await reportApi.downloadPreparationReport();
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      const date = new Date().toISOString().split('T')[0];
      link.setAttribute('download', `preparation-report-${date}.xlsx`);
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
      toast.success('Report downloaded successfully!');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to download report');
    } finally {
      setDownloading(false);
    }
  };

  return (
    <div className="animate-fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Reports</h1>
          <p className="page-subtitle">Download daily preparation reports for delivery planning</p>
        </div>
      </div>

      <div className="grid-2">
        {/* Main report card */}
        <div className="card">
          <div className="flex items-center gap-md mb-lg">
            <div className="stat-icon" style={{ background: 'rgba(34,197,94,0.12)' }}>
              <FileSpreadsheet size={24} color="var(--primary)" />
            </div>
            <div>
              <h3>Daily Preparation Report</h3>
              <p className="text-muted" style={{ fontSize: '0.82rem' }}>
                Auto-generated every night at 11 PM
              </p>
            </div>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '12px', marginBottom: '24px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', padding: '12px', background: 'var(--bg-elevated)', borderRadius: 'var(--radius-md)' }}>
              <span style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Format</span>
              <span className="badge badge-success">Excel (.xlsx)</span>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', padding: '12px', background: 'var(--bg-elevated)', borderRadius: 'var(--radius-md)' }}>
              <span style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Contents</span>
              <span style={{ fontSize: '0.82rem', color: 'var(--text-muted)', textAlign: 'right' }}>
                Customer info, delivery time, box type
              </span>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', padding: '12px', background: 'var(--bg-elevated)', borderRadius: 'var(--radius-md)' }}>
              <span style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>Includes</span>
              <span style={{ fontSize: '0.82rem', color: 'var(--text-muted)', textAlign: 'right' }}>
                Only ACTIVE next-day deliveries
              </span>
            </div>
          </div>

          <button
            id="btn-download-report"
            className="btn btn-primary w-full btn-lg"
            onClick={handleDownload}
            disabled={downloading}
          >
            {downloading
              ? <span className="spinner" style={{ width: 18, height: 18 }} />
              : <Download size={18} />}
            {downloading ? 'Generating report...' : 'Download Today\'s Report'}
          </button>
        </div>

        {/* Schedule info card */}
        <div className="card">
          <div className="flex items-center gap-sm mb-md">
            <Clock size={18} color="var(--accent)" />
            <h3 style={{ fontSize: '1rem' }}>Scheduler Info</h3>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-md)' }}>
            {[
              { time: '11:00 PM', task: 'Generate delivery orders for next day', color: 'var(--primary)' },
              { time: '11:30 PM', task: 'Calculate total boxes required', color: 'var(--info)' },
              { time: '11:45 PM', task: 'Generate preparation Excel report', color: 'var(--accent)' },
              { time: '12:00 AM', task: 'Send SMS to expiring subscriptions', color: 'var(--warning)' },
            ].map(({ time, task, color }) => (
              <div key={time} className="flex gap-sm" style={{ alignItems: 'flex-start' }}>
                <span style={{ color, fontSize: '0.78rem', fontWeight: 700, minWidth: 72, paddingTop: 2 }}>
                  {time}
                </span>
                <span style={{ fontSize: '0.82rem', color: 'var(--text-secondary)' }}>{task}</span>
              </div>
            ))}
          </div>

          <div className="flex gap-sm mt-lg" style={{ padding: '12px', background: 'rgba(245,158,11,0.08)', borderRadius: 'var(--radius-md)', border: '1px solid rgba(245,158,11,0.2)' }}>
            <AlertTriangle size={16} color="var(--warning)" style={{ flexShrink: 0, marginTop: 2 }} />
            <p style={{ fontSize: '0.8rem', color: 'var(--warning)' }}>
              The manual download button pulls the most recently generated report. If called before midnight, it will show today's scheduled deliveries.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
