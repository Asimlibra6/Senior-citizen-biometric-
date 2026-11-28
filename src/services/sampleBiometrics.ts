/**
 * Procedural Generator for Realistic Senior Biometric Impressions
 * Generates worn fingerprints, dry skin micro-cracks, faint valleys, and tremor jitter
 * for real-time testing and seamless demonstration.
 */

export class SampleBiometricsGenerator {
  public static generateSeniorFingerprint(
    type: 'worn_thumb' | 'dry_index' | 'arthritis_hand' | 'faint_little',
    jitter: number = 0
  ): string {
    const canvas = document.createElement('canvas');
    canvas.width = 360;
    canvas.height = 420;
    const ctx = canvas.getContext('2d')!;

    // Background: Natural senior warm skin tone with slight lighting gradient
    const grad = ctx.createRadialGradient(180, 210, 40, 180, 210, 190);
    grad.addColorStop(0, '#e8cbb8');
    grad.addColorStop(0.7, '#d4b29c');
    grad.addColorStop(1, '#b8927b');
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, canvas.width, canvas.height);

    // Finger contour boundary (oval)
    ctx.save();
    ctx.beginPath();
    ctx.ellipse(180 + (Math.random() - 0.5) * jitter, 210 + (Math.random() - 0.5) * jitter, 120, 160, 0, 0, Math.PI * 2);
    ctx.clip();

    // Base contact pressure
    ctx.fillStyle = 'rgba(195, 155, 135, 0.4)';
    ctx.fill();

    // Generate concentric elliptical epidermal friction ridges (whorls / loops)
    const ridgeCount = 42;
    const centerX = 180;
    const centerY = 210;

    for (let i = 4; i < ridgeCount; i++) {
      const rX = i * 4.2;
      const rY = i * 5.2;

      ctx.beginPath();
      // Add dermal irregularities
      for (let angle = 0; angle <= Math.PI * 2; angle += 0.08) {
        // Natural dermal waviness + tremor jitter
        const wave = Math.sin(angle * 7 + i) * 1.5 + (Math.random() - 0.5) * (jitter * 0.8);
        const curX = centerX + Math.cos(angle) * (rX + wave);
        const curY = centerY + Math.sin(angle) * (rY + wave);

        if (angle === 0) {
          ctx.moveTo(curX, curY);
        } else {
          ctx.lineTo(curX, curY);
        }
      }
      ctx.closePath();

      // Ridge color: faint dermal furrow
      // In elderly citizens, ridges are less prominent and shallower
      const faintFactor = type === 'worn_thumb' || type === 'faint_little' ? 0.28 : 0.45;
      const alpha = Math.max(0.12, Math.min(0.65, Math.sin(i * 0.3) * 0.2 + faintFactor));

      ctx.strokeStyle = `rgba(88, 54, 38, ${alpha})`;
      ctx.lineWidth = type === 'worn_thumb' ? 1.8 : 2.2;
      ctx.stroke();
    }

    // Minutiae: Ridge endings and bifurcations
    for (let m = 0; m < 18; m++) {
      const mAngle = (m / 18) * Math.PI * 2;
      const mRadius = 40 + m * 5;
      const mx = centerX + Math.cos(mAngle) * mRadius;
      const my = centerY + Math.sin(mAngle) * mRadius;

      ctx.fillStyle = 'rgba(75, 42, 28, 0.55)';
      ctx.beginPath();
      ctx.arc(mx, my, 2.5, 0, Math.PI * 2);
      ctx.fill();
    }

    // Dry skin fissures / micro-cracks (breaks across ridges)
    if (type === 'dry_index' || type === 'worn_thumb') {
      ctx.strokeStyle = 'rgba(230, 205, 190, 0.85)'; // light crack line breaking ridges
      ctx.lineWidth = 2.5;

      for (let c = 0; c < 5; c++) {
        const startY = 120 + c * 40 + (Math.random() - 0.5) * 15;
        ctx.beginPath();
        ctx.moveTo(100, startY);
        ctx.quadraticCurveTo(180, startY + (c % 2 === 0 ? 12 : -12), 260, startY + 8);
        ctx.stroke();
      }
    }

    ctx.restore();

    // Finger border shadow
    ctx.strokeStyle = 'rgba(60, 30, 15, 0.3)';
    ctx.lineWidth = 3;
    ctx.beginPath();
    ctx.ellipse(180, 210, 120, 160, 0, 0, Math.PI * 2);
    ctx.stroke();

    return canvas.toDataURL('image/png');
  }

  public static generateSeniorHandSlap(): string {
    const canvas = document.createElement('canvas');
    canvas.width = 480;
    canvas.height = 360;
    const ctx = canvas.getContext('2d')!;

    // Dark scanning plate glass background
    ctx.fillStyle = '#1e293b';
    ctx.fillRect(0, 0, canvas.width, canvas.height);

    // Four finger impressions side by side on glass
    const fingers = [
      { x: 100, y: 150, w: 32, h: 65, name: 'Index' },
      { x: 190, y: 130, w: 34, h: 75, name: 'Middle' },
      { x: 280, y: 145, w: 32, h: 68, name: 'Ring' },
      { x: 370, y: 180, w: 28, h: 52, name: 'Little' },
    ];

    fingers.forEach((f) => {
      // Glow contact
      const rad = ctx.createRadialGradient(f.x, f.y, 5, f.x, f.y, f.h);
      rad.addColorStop(0, 'rgba(255, 235, 220, 0.8)');
      rad.addColorStop(0.6, 'rgba(215, 175, 150, 0.45)');
      rad.addColorStop(1, 'rgba(30, 41, 59, 0)');
      ctx.fillStyle = rad;
      ctx.fillRect(f.x - f.w * 1.5, f.y - f.h * 1.2, f.w * 3, f.h * 2.4);

      // Impression oval
      ctx.fillStyle = 'rgba(240, 210, 190, 0.7)';
      ctx.beginPath();
      ctx.ellipse(f.x, f.y, f.w, f.h, 0, 0, Math.PI * 2);
      ctx.fill();

      // Ridges
      for (let r = 6; r < 24; r += 3) {
        ctx.strokeStyle = 'rgba(100, 60, 40, 0.4)';
        ctx.lineWidth = 1.5;
        ctx.beginPath();
        ctx.ellipse(f.x, f.y, r * 1.2, r * 2.2, 0, 0, Math.PI * 2);
        ctx.stroke();
      }
    });

    return canvas.toDataURL('image/png');
  }
}
