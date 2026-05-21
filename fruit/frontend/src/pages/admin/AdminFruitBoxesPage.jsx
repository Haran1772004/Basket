import { useEffect, useState } from 'react';
import { fruitBoxApi } from '../../api/services';
import { Plus, Edit3, ToggleLeft, ToggleRight, X } from 'lucide-react';
import toast from 'react-hot-toast';

const EMPTY_FORM = { name: '', description: '', contents: '', pricePerUnit: '', quantityInStock: '', active: true };

function FruitBoxModal({ box, onClose, onSaved }) {
  const [form, setForm] = useState(box || EMPTY_FORM);
  const [loading, setLoading] = useState(false);

  const set = (f) => (e) => setForm({ ...form, [f]: e.target.value });

  const handleSave = async (e) => {
    e.preventDefault();
    if (!form.name.trim() || !form.description.trim() || !form.contents.trim() || !form.pricePerUnit || form.quantityInStock === '') { 
      toast.error('All fields are required'); 
      return; 
    }
    setLoading(true);
    try {
      if (box?.id) {
        await fruitBoxApi.update(box.id, form);
        toast.success('Fruit box updated!');
      } else {
        await fruitBoxApi.create(form);
        toast.success('Fruit box created!');
      }
      onSaved();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to save');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={(e) => e.target === e.currentTarget && onClose()}>
      <div className="modal">
        <div className="modal-header">
          <h2 className="modal-title">{box?.id ? 'Edit Fruit Box' : 'New Fruit Box'}</h2>
          <button className="btn btn-ghost btn-sm" onClick={onClose}><X size={16} /></button>
        </div>
        <form onSubmit={handleSave} style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
          <div className="form-group">
            <label className="form-label">Box Name</label>
            <input className="form-control" placeholder="e.g. Premium Tropical Box" value={form.name} onChange={set('name')} required />
          </div>
          <div className="form-group">
            <label className="form-label">Description</label>
            <textarea className="form-control" placeholder="Brief description of the box..." rows={3} value={form.description} onChange={set('description')} />
          </div>
          <div className="form-group">
            <label className="form-label">Contents</label>
            <textarea className="form-control" placeholder="List of fruits/items in the box (e.g. Apples, Bananas, Oranges)" rows={2} value={form.contents} onChange={set('contents')} required />
          </div>
          <div className="form-group">
            <label className="form-label">Price (₹)</label>
            <input type="number" className="form-control" placeholder="e.g. 50" min="0.01" max="10000" step="0.01" value={form.pricePerUnit} onChange={set('pricePerUnit')} required />
          </div>
          <div className="form-group">
            <label className="form-label">Quantity in Stock</label>
            <input type="number" className="form-control" placeholder="e.g. 10" min="0" value={form.quantityInStock} onChange={set('quantityInStock')} required />
          </div>
          <div className="flex gap-sm" style={{ marginTop: '8px' }}>
            <button type="button" className="btn btn-outline" onClick={onClose}>Cancel</button>
            <button type="submit" className="btn btn-primary w-full" disabled={loading}>
              {loading ? <span className="spinner" style={{ width: 16, height: 16 }} /> : null}
              {loading ? 'Saving...' : box?.id ? 'Update Box' : 'Create Box'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default function AdminFruitBoxesPage() {
  const [boxes, setBoxes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [modal, setModal] = useState(null); // null | 'create' | box object

  const fetchBoxes = () => {
    setLoading(true);
    fruitBoxApi.getAll()
      .then((res) => setBoxes(res.data.data?.content || res.data.data || []))
      .catch(() => toast.error('Failed to load boxes'))
      .finally(() => setLoading(false));
  };

  useEffect(() => { fetchBoxes(); }, []);

  const handleToggle = async (box) => {
    try {
      if (box.active) {
        await fruitBoxApi.deactivate(box.id);
        toast.success(`${box.name} deactivated`);
      } else {
        await fruitBoxApi.update(box.id, { ...box, active: true });
        toast.success(`${box.name} activated`);
      }
      fetchBoxes();
    } catch (err) {
      toast.error('Failed to update status');
    }
  };

  return (
    <div className="animate-fade-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Fruit Boxes</h1>
          <p className="page-subtitle">Manage your fruit box catalog</p>
        </div>
        <button id="btn-create-fruitbox" className="btn btn-primary" onClick={() => setModal('create')}>
          <Plus size={16} /> New Fruit Box
        </button>
      </div>

      {loading ? (
        <div className="loader-overlay"><div className="spinner" /></div>
      ) : (
        <div className="table-wrapper">
          <table className="table">
            <thead>
              <tr>
                <th>#</th>
                <th>Name</th>
                <th>Description</th>
                <th>Contents</th>
                <th>Price</th>
                <th>Stock</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {boxes.map((b, i) => (
                <tr key={b.id}>
                  <td style={{ color: 'var(--text-muted)' }}>{i + 1}</td>
                  <td style={{ fontWeight: 600 }}>{b.name}</td>
                  <td style={{ maxWidth: 200, color: 'var(--text-muted)' }} className="truncate">{b.description}</td>
                  <td style={{ maxWidth: 200, color: 'var(--text-muted)' }} className="truncate">{b.contents}</td>
                  <td>
                    <span style={{
                      background: 'var(--primary-glow)', color: 'var(--primary)',
                      border: '1px solid rgba(34,197,94,0.25)', padding: '3px 10px',
                      borderRadius: 'var(--radius-full)', fontSize: '0.9rem', fontWeight: 700
                    }}>
                      ₹{b.pricePerUnit}
                    </span>
                  </td>
                  <td>{b.quantityInStock}</td>
                  <td>
                    <span className={`badge ${b.active ? 'badge-success' : 'badge-error'}`}>
                      {b.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td>
                    <div className="flex gap-sm">
                      <button
                        id={`btn-edit-box-${b.id}`}
                        className="btn btn-outline btn-sm"
                        onClick={() => setModal(b)}
                      >
                        <Edit3 size={13} /> Edit
                      </button>
                      <button
                        id={`btn-toggle-box-${b.id}`}
                        className={`btn btn-sm ${b.active ? 'btn-danger' : 'btn-outline'}`}
                        onClick={() => handleToggle(b)}
                      >
                        {b.active ? <ToggleLeft size={13} /> : <ToggleRight size={13} />}
                        {b.active ? 'Deactivate' : 'Activate'}
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {modal && (
        <FruitBoxModal
          box={modal === 'create' ? null : modal}
          onClose={() => setModal(null)}
          onSaved={() => { setModal(null); fetchBoxes(); }}
        />
      )}
    </div>
  );
}
