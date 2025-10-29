import React, { useState } from 'react';
import {
  Container,
  Typography,
  TextField,
  Button,
  Paper,
  Box,
} from '@mui/material';
import SearchIcon from '@mui/icons-material/Search';
import { getTrackMetadata } from '../services/api';
import { useAuth } from '../context/AuthContext';
import AuthDialog from '../components/AuthDialog';
import TrackCard from '../components/TrackCard';
import ErrorAlert from '../components/ErrorAlert';
import LoadingSpinner from '../components/LoadingSpinner';
import type { TrackMetadata } from '../types';

const SearchTrackPage: React.FC = () => {
  const { credentials, saveCredentials, hasCredentials } = useAuth();
  const [isrc, setIsrc] = useState('');
  const [track, setTrack] = useState<TrackMetadata | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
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

    await performSearch(credentials.username, credentials.password);
  };

  const performSearch = async (username: string, password: string) => {
    setLoading(true);
    setError('');
    setTrack(null);

    try {
      const data = await getTrackMetadata(isrc.trim().toUpperCase(), username, password);
      setTrack(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'An error occurred');
    } finally {
      setLoading(false);
    }
  };

  const handleAuthSubmit = (username: string, password: string) => {
    saveCredentials(username, password);
    setShowAuthDialog(false);
    performSearch(username, password);
  };

  return (
    <Container maxWidth="md">
      <Paper elevation={3} sx={{ p: 4, mt: 4 }}>
        <Typography variant="h4" component="h1" gutterBottom>
          Search Track
        </Typography>
        <Typography variant="body1" color="text.secondary" paragraph>
          Search for previously stored track metadata by entering an ISRC code.
        </Typography>

        <Box component="form" onSubmit={handleSubmit} sx={{ mt: 3 }}>
          <ErrorAlert error={error} onClose={() => setError('')} />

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
            startIcon={<SearchIcon />}
            disabled={loading || !isrc.trim()}
          >
            {loading ? 'Searching...' : 'Search Track'}
          </Button>
        </Box>

        {loading && <LoadingSpinner message="Retrieving track data..." />}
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

export default SearchTrackPage;

