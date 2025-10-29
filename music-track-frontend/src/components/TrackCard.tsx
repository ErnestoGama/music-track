import React, { useState } from 'react';
import {
  Card,
  CardContent,
  CardMedia,
  Typography,
  Box,
  Chip,
  Grid,
  Skeleton,
  Alert,
} from '@mui/material';
import AlbumIcon from '@mui/icons-material/Album';
import PersonIcon from '@mui/icons-material/Person';
import TimerIcon from '@mui/icons-material/Timer';
import ExplicitIcon from '@mui/icons-material/Explicit';
import type { TrackMetadata } from '../types';

interface TrackCardProps {
  track: TrackMetadata;
}

const TrackCard: React.FC<TrackCardProps> = ({ track }) => {
  const [imageLoading, setImageLoading] = useState(true);
  const [imageError, setImageError] = useState(false);

  const formatDuration = (seconds: number): string => {
    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = seconds % 60;
    return `${minutes}:${remainingSeconds.toString().padStart(2, '0')}`;
  };

  const handleImageLoad = () => {
    setImageLoading(false);
  };

  const handleImageError = () => {
    setImageLoading(false);
    setImageError(true);
  };

  const imageUrlWithAuth = `http://localhost:8080/codechallenge/getCover?isrc=${track.isrc}`;

  return (
    <Card sx={{ maxWidth: 600, mx: 'auto', mt: 3 }}>
      <Box sx={{ position: 'relative' }}>
        {imageLoading && (
          <Skeleton
            variant="rectangular"
            width="100%"
            height={400}
            animation="wave"
          />
        )}
        {imageError ? (
          <Box
            sx={{
              height: 400,
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              bgcolor: 'grey.200',
            }}
          >
            <Alert severity="warning">Cover image not available</Alert>
          </Box>
        ) : (
          <CardMedia
            component="img"
            height="400"
            image={imageUrlWithAuth}
            alt={`${track.name} cover`}
            sx={{ display: imageLoading ? 'none' : 'block' }}
            onLoad={handleImageLoad}
            onError={handleImageError}
            crossOrigin="use-credentials"
          />
        )}
        {track.isExplicit && (
          <Chip
            icon={<ExplicitIcon />}
            label="Explicit"
            color="error"
            size="small"
            sx={{ position: 'absolute', top: 10, right: 10 }}
          />
        )}
      </Box>
      <CardContent>
        <Typography variant="h5" component="div" gutterBottom fontWeight="bold">
          {track.name}
        </Typography>
        
        <Grid container spacing={2} sx={{ mt: 1 }}>
          <Grid item xs={12}>
            <Box display="flex" alignItems="center" gap={1}>
              <PersonIcon color="action" />
              <Typography variant="body1" color="text.secondary">
                <strong>Artist:</strong> {track.artistName}
              </Typography>
            </Box>
          </Grid>
          
          <Grid item xs={12}>
            <Box display="flex" alignItems="center" gap={1}>
              <AlbumIcon color="action" />
              <Typography variant="body1" color="text.secondary">
                <strong>Album:</strong> {track.albumName}
              </Typography>
            </Box>
          </Grid>
          
          <Grid item xs={12}>
            <Box display="flex" alignItems="center" gap={1}>
              <TimerIcon color="action" />
              <Typography variant="body1" color="text.secondary">
                <strong>Duration:</strong> {formatDuration(track.playbackSeconds)}
              </Typography>
            </Box>
          </Grid>
          
          <Grid item xs={12}>
            <Typography variant="body2" color="text.secondary">
              <strong>ISRC:</strong> {track.isrc}
            </Typography>
          </Grid>
          
          <Grid item xs={12}>
            <Typography variant="body2" color="text.secondary">
              <strong>Album ID:</strong> {track.albumId}
            </Typography>
          </Grid>
        </Grid>
      </CardContent>
    </Card>
  );
};

export default TrackCard;