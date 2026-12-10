import { useEffect, useState } from 'react'
import '../styles/motion-background.css'

interface MotionBackgroundProps {
  /** Optional local or remote video URL (e.g. "/food-bg.mp4") */
  videoSrc?: string
  /** Optional poster image shown while video loads */
  posterSrc?: string
  /** Slightly warmer tint for Register vs Login */
  variant?: 'login' | 'register'
}

export const MotionBackground = ({
  videoSrc,
  posterSrc,
  variant = 'login',
}: MotionBackgroundProps) => {
  const [videoFailed, setVideoFailed] = useState(false)
  const [prefersReducedMotion, setPrefersReducedMotion] = useState(false)
  const variantClass =
    variant === 'register'
      ? 'qb-motion-bg--register'
      : 'qb-motion-bg--login'

  useEffect(() => {
    const mq = window.matchMedia('(prefers-reduced-motion: reduce)')
    setPrefersReducedMotion(mq.matches)
    const onChange = () => setPrefersReducedMotion(mq.matches)
    mq.addEventListener('change', onChange)
    return () => mq.removeEventListener('change', onChange)
  }, [])

  const showVideo = Boolean(videoSrc) && !videoFailed && !prefersReducedMotion

  return (
    <div
      aria-hidden="true"
      className={`qb-motion-bg ${variantClass}`}
    >
      {showVideo && (
        <video
          className="qb-motion-video"
          src={videoSrc}
          poster={posterSrc}
          autoPlay
          loop
          muted
          playsInline
          onError={() => setVideoFailed(true)}
        />
      )}

      <div className="qb-orb qb-orb--one" />
      <div className="qb-orb qb-orb--two" />
      <div className="qb-orb qb-orb--three" />

      {/* Animated background images from src/assets */}
      <div className="qb-media-item qb-media--biryani-combo" />
      <div className="qb-media-item qb-media--bourbique" />
      <div className="qb-media-item qb-media--mutton-bone" />
      <div className="qb-media-item qb-media--valuable-quote" />

      <div className="qb-motion-scrim" />
    </div>
  )
}

