import React, { useState } from 'react';
import {
  Container,
  Typography,
  TextField,
  Button,
  Paper,
  Box,
  Alert,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import { createTrack } from '../services/api';
import { useAuth } from '../context/AuthContext';
import AuthDialog from '../components/AuthDialog';
import TrackCard from '../components/TrackCard';
import ErrorAlert from '../components/ErrorAlert';
import LoadingSpinner from '../components/LoadingSpinner';
import type { TrackMetadata } from '../types';

const CreateTrackPage: React.FC = () => {
  const { credentials, saveCredentials, hasCredentials } = useAuth();
  const [isrc, setIsrc] = useState('');
  const [track, setTrack] = useState<TrackMetadata | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState(false);
  const [showAuthDialog, setShowAuthDialog] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!isrc.trim()) {
      setError('Please enter an ISRC code');
      return;
    }

    if (!hasCredentials()) {
      setShowAuthDialog(true);
      return;
    }

    await performCreateTrack(credentials.username, credentials.password);
  };

  const performCreateTrack = async (username: string, password: string) => {
    setLoading(true);
    setError('');
    setSuccess(false);
    setTrack(null);

    try {
      const data = await createTrack(isrc.trim().toUpperCase(), username, password);
      setTrack(data);
      setSuccess(true);
      setIsrc('');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'An error occurred');
    } finally {
      setLoading(false);
    }
  };

  const handleAuthSubmit = (username: string, password: string) => {
    saveCredentials(username, password);
    setShowAuthDialog(false);
    performCreateTrack(username, password);
  };

  return (
    <Container maxWidth="md">
      <Paper elevation={3} sx={{ p: 4, mt: 4 }}>
        <Typography variant="h4" component="h1" gutterBottom>
          Create New Track
        </Typography>
        <Typography variant="body1" color="text.secondary" paragraph>
          Enter an ISRC code to fetch track metadata from Spotify and save it to
          the database.
        </Typography>

        <Box component="form" onSubmit={handleSubmit} sx={{ mt: 3 }}>
          <ErrorAlert error={error} onClose={() => setError('')} />

          {success && (
            <Alert severity="success" sx={{ mb: 2 }}>
              Track created successfully!
            </Alert>
          )}

          <TextField
            fullWidth
            label="ISRC Code"
            variant="outlined"
            placeholder="e.g., USMC18620549"
            value={isrc}
            onChange={(e) => setIsrc(e.target.value)}
            disabled={loading}
            helperText="International Standard Recording Code (12 characters)"
            sx={{ mb: 3 }}
          />

          <Button
            type="submit"
            variant="contained"
            size="large"
            fullWidth
            startIcon={<AddIcon />}
            disabled={loading || !isrc.trim()}
          >
            {loading ? 'Creating...' : 'Create Track'}
          </Button>
        </Box>

        {loading && <LoadingSpinner message="Fetching track data from Spotify..." />}
      </Paper>

      {track && <TrackCard track={track} />}

      <AuthDialog
        open={showAuthDialog}
        onSubmit={handleAuthSubmit}
        onCancel={() => setShowAuthDialog(false)}
      />
    </Container>
  );
};

export default CreateTrackPage;