export interface TrackMetadata {
  isrc: string;
  name: string;
  artistName: string;
  albumName: string;
  albumId: string;
  isExplicit: boolean;
  playbackSeconds: number;
}

export interface Credentials {
  username: string;
  password: string;
}