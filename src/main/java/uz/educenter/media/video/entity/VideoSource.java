package uz.educenter.media.video.entity;

public enum VideoSource {
    /** File uploaded to FileStorage, played through a signed link. */
    UPLOAD,
    /** YouTube or Vimeo link. */
    EXTERNAL_URL
}
