import { useState } from 'react';
import type { FormEvent } from 'react';
import {
  Alert, Autocomplete, Box, Button, Dialog, DialogActions, DialogContent, DialogTitle,
  Stack, TextField, Typography
} from '@mui/material';
import DataTable from '../../components/DataTable/DataTable';
import { useCreateDemand, useDemands } from '../../features/demand/demandApi';
import { useProjects } from '../../features/workforce/workforceApi';
import { useSkills } from '../../features/skill/skillApi';
import type { Demand } from '../../types/demand.types';
import type { Project } from '../../types/workforce.types';
import type { Skill } from '../../types/skill.types';
import { SkillStatus } from '../../types/enums';

const initialForm = {
  requesterName: '', requesterEmail: '', deliveryLead: '', requestedDate: '',
  requiredRole: '', requiredSeniority: '', startDate: '', endDate: '',
  numberOfResources: '1', requestSource: '', notes: ''
};

function DemandsPage(): JSX.Element {
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(20);
  const [open, setOpen] = useState(false);
  const [selected, setSelected] = useState<Demand | null>(null);
  const [form, setForm] = useState(initialForm);
  const [project, setProject] = useState<Project | null>(null);
  const [skills, setSkills] = useState<Skill[]>([]);
  const [projectSearch, setProjectSearch] = useState('');
  const [skillSearch, setSkillSearch] = useState('');
  const [error, setError] = useState('');
  const demands = useDemands(page, size);
  const projects = useProjects({ status: 'ACTIVE', search: projectSearch || undefined, size: 20 });
  const skillOptions = useSkills({ status: SkillStatus.ACTIVE, search: skillSearch || undefined, size: 20 });
  const create = useCreateDemand();

  const change = (field: keyof typeof initialForm, value: string) => setForm((current) => ({ ...current, [field]: value }));
  const closeForm = () => {
    setOpen(false);
    setForm(initialForm);
    setProject(null);
    setSkills([]);
    setProjectSearch('');
    setSkillSearch('');
    setError('');
  };
  const submit = async (event: FormEvent) => {
    event.preventDefault();
    if (!project || skills.length === 0) {
      setError('Select an active project and at least one active skill.');
      return;
    }
    if (form.startDate > form.endDate) {
      setError('Start date must be on or before end date.');
      return;
    }
    setError('');
    try {
      await create.mutateAsync({
        ...form, requesterEmail: form.requesterEmail || undefined,
        projectId: project.id, skillIds: skills.map((skill) => skill.id),
        numberOfResources: Number(form.numberOfResources)
      });
      closeForm();
    } catch {
      setError('The draft could not be saved. Check the entered data and try again.');
    }
  };

  return (
    <Stack spacing={2}>
      <Box display="flex" justifyContent="space-between" alignItems="center">
        <Typography variant="h4">Demands</Typography>
        <Button variant="contained" onClick={() => setOpen(true)}>Register demand</Button>
      </Box>
      <Alert severity="info">
        Registration is draft-only. Skill levels, approval, staffing and allocations are not yet available.
      </Alert>
      <DataTable<Demand>
        rows={demands.data?.content ?? []}
        loading={demands.isLoading}
        error={demands.isError ? 'Unable to load demands.' : null}
        emptyMessage="No demand drafts yet."
        onRowClick={setSelected}
        columns={[
          { key: 'projectName', label: 'Project' },
          { key: 'requiredRole', label: 'Role' },
          { key: 'numberOfResources', label: 'Resources' },
          { key: 'startDate', label: 'Start date' },
          { key: 'status', label: 'Status' }
        ]}
        pagination={{
          page, size, total: demands.data?.page.totalElements ?? 0,
          onPageChange: setPage,
          onSizeChange: (value) => { setSize(value); setPage(0); }
        }}
      />
      <Dialog open={open} onClose={create.isPending ? undefined : closeForm} maxWidth="md" fullWidth>
        <Box component="form" onSubmit={submit}>
          <DialogTitle>Register demand draft</DialogTitle>
          <DialogContent>
            <Stack spacing={2} sx={{ mt: 1 }}>
              <Alert severity="info">Select skills without levels; the level scale is awaiting a decision.</Alert>
              {error && <Alert severity="error">{error}</Alert>}
              {(projects.isError || skillOptions.isError) && (
                <Alert severity="error">Unable to load projects or skills. Retry before saving.</Alert>
              )}
              <Autocomplete
                options={projects.data?.content ?? []} value={project}
                onChange={(_, value) => setProject(value)}
                onInputChange={(_, value, reason) => { if (reason === 'input' || reason === 'clear') setProjectSearch(value); }}
                isOptionEqualToValue={(a, b) => a.id === b.id}
                getOptionLabel={(item) => `${item.name} (${item.code})`}
                filterOptions={(options) => options}
                loading={projects.isFetching}
                renderInput={(params) => <TextField {...params} label="Active project" required />}
              />
              <TextField label="Requester name" required value={form.requesterName} inputProps={{ maxLength: 255 }} onChange={(e) => change('requesterName', e.target.value)} />
              <TextField label="Requester email" type="email" value={form.requesterEmail} inputProps={{ maxLength: 255 }} onChange={(e) => change('requesterEmail', e.target.value)} />
              <TextField label="Delivery lead" required value={form.deliveryLead} inputProps={{ maxLength: 255 }} onChange={(e) => change('deliveryLead', e.target.value)} />
              <TextField label="Requested date" type="date" required InputLabelProps={{ shrink: true }} value={form.requestedDate} onChange={(e) => change('requestedDate', e.target.value)} />
              <TextField label="Required role" required value={form.requiredRole} inputProps={{ maxLength: 255 }} onChange={(e) => change('requiredRole', e.target.value)} />
              <TextField label="Required seniority" required value={form.requiredSeniority} inputProps={{ maxLength: 50 }} onChange={(e) => change('requiredSeniority', e.target.value)} />
              <Autocomplete
                multiple options={skillOptions.data?.content ?? []} value={skills}
                onChange={(_, value) => setSkills(value)}
                onInputChange={(_, value, reason) => { if (reason === 'input' || reason === 'clear') setSkillSearch(value); }}
                isOptionEqualToValue={(a, b) => a.id === b.id}
                getOptionLabel={(item) => item.name}
                filterOptions={(options) => options}
                loading={skillOptions.isFetching}
                renderInput={(params) => <TextField {...params} label="Required skills" helperText="Search the active skill catalog." />}
              />
              <TextField label="Start date" type="date" required InputLabelProps={{ shrink: true }} value={form.startDate} onChange={(e) => change('startDate', e.target.value)} />
              <TextField label="End date" type="date" required InputLabelProps={{ shrink: true }} value={form.endDate} onChange={(e) => change('endDate', e.target.value)} />
              <TextField label="Number of resources" type="number" required inputProps={{ min: 1, step: 1 }} value={form.numberOfResources} onChange={(e) => change('numberOfResources', e.target.value)} />
              <TextField label="Request source" required value={form.requestSource} inputProps={{ maxLength: 50 }} onChange={(e) => change('requestSource', e.target.value)} />
              <TextField label="Notes" multiline minRows={2} value={form.notes} onChange={(e) => change('notes', e.target.value)} />
            </Stack>
          </DialogContent>
          <DialogActions>
            <Button onClick={closeForm} disabled={create.isPending}>Cancel</Button>
            <Button type="submit" variant="contained" disabled={create.isPending || projects.isError || skillOptions.isError}>Save draft</Button>
          </DialogActions>
        </Box>
      </Dialog>
      <Dialog open={Boolean(selected)} onClose={() => setSelected(null)} maxWidth="sm" fullWidth>
        <DialogTitle>Demand draft</DialogTitle>
        <DialogContent>
          {selected && (
            <Stack spacing={1}>
              <Typography>Project: {selected.projectName}</Typography>
              <Typography>Requester: {selected.requesterName}{selected.requesterEmail ? ` (${selected.requesterEmail})` : ''}</Typography>
              <Typography>Delivery lead: {selected.deliveryLead}</Typography>
              <Typography>Requested: {selected.requestedDate}</Typography>
              <Typography>Role: {selected.requiredRole} / {selected.requiredSeniority}</Typography>
              <Typography>Skills: {selected.skills.map((skill) => skill.name).join(', ')}</Typography>
              <Typography>Dates: {selected.startDate} – {selected.endDate}</Typography>
              <Typography>Resources: {selected.numberOfResources}</Typography>
              <Typography>Source: {selected.requestSource}</Typography>
              <Typography>Status: {selected.status}</Typography>
              {selected.notes && <Typography>Notes: {selected.notes}</Typography>}
            </Stack>
          )}
        </DialogContent>
        <DialogActions><Button onClick={() => setSelected(null)}>Close</Button></DialogActions>
      </Dialog>
    </Stack>
  );
}

export default DemandsPage;
