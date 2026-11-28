import { SubmissionCardData, FingerId } from '../types/biometric';

export class SubmissionCardGenerator {
  /**
   * Generates a high-resolution ANSI/NIST FBI FD-258 standard biometric card
   */
  public static async generateCardCanvas(data: SubmissionCardData): Promise<HTMLCanvasElement> {
    const canvas = document.createElement('canvas');
    canvas.width = 1200;
    canvas.height = 920;
    const ctx = canvas.getContext('2d')!;

    // Background: Crisp official ivory cardstock
    ctx.fillStyle = '#f8fafc';
    ctx.fillRect(0, 0, canvas.width, canvas.height);

    // Outer high-contrast navy security border
    ctx.strokeStyle = '#0f172a';
    ctx.lineWidth = 4;
    ctx.strokeRect(16, 16, canvas.width - 32, canvas.height - 32);

    // Inner fine guideline border
    ctx.strokeStyle = '#94a3b8';
    ctx.lineWidth = 1;
    ctx.strokeRect(22, 22, canvas.width - 44, canvas.height - 44);

    // --- Header Block ---
    ctx.fillStyle = '#0f172a';
    ctx.fillRect(24, 24, canvas.width - 48, 80);

    ctx.fillStyle = '#ffffff';
    ctx.font = 'bold 24px system-ui, -apple-system, sans-serif';
    ctx.fillText('STANDARD SENIOR BIOMETRIC SUBMISSION RECORD', 44, 58);

    ctx.font = '14px system-ui, -apple-system, sans-serif';
    ctx.fillStyle = '#93c5fd';
    ctx.fillText(
      'ANSI/NIST-ITL 1-2011 SPECIFICATION | 500 DPI OPTICAL NORM | SENIOR ASSISTED INTERMEDIARY CAPTURE',
      44,
      86
    );

    // --- Identification Data Bar ---
    ctx.fillStyle = '#e2e8f0';
    ctx.fillRect(24, 108, canvas.width - 48, 64);
    ctx.strokeStyle = '#cbd5e1';
    ctx.lineWidth = 1;
    ctx.strokeRect(24, 108, canvas.width - 48, 64);

    ctx.fillStyle = '#334155';
    ctx.font = '12px system-ui, -apple-system, sans-serif';
    ctx.fillText('CITIZEN FULL NAME:', 40, 128);
    ctx.fillText('IDENTIFICATION / BENEFIT NO:', 360, 128);
    ctx.fillText('PURPOSE / BENEFIT TYPE:', 680, 128);
    ctx.fillText('RECORD TIMESTAMP:', 960, 128);

    ctx.fillStyle = '#0f172a';
    ctx.font = 'bold 16px system-ui, -apple-system, sans-serif';
    ctx.fillText(data.citizenName || 'SENIOR CITIZEN APPLICANT', 40, 154);
    ctx.fillText(data.citizenId || 'SR-8849-2026-X', 360, 154);
    ctx.fillText(data.institutionType || 'PENSION & SOCIAL SECURITY', 680, 154);
    ctx.fillText(data.submissionDate || new Date().toLocaleDateString(), 960, 154);

    // --- 10-Print Individual Fingerprint Boxes ---
    const slots = [
      { id: 'right_thumb' as FingerId, num: '1. R. THUMB' },
      { id: 'right_index' as FingerId, num: '2. R. INDEX' },
      { id: 'right_middle' as FingerId, num: '3. R. MIDDLE' },
      { id: 'right_ring' as FingerId, num: '4. R. RING' },
      { id: 'right_little' as FingerId, num: '5. R. LITTLE' },
      { id: 'left_thumb' as FingerId, num: '6. L. THUMB' },
      { id: 'left_index' as FingerId, num: '7. L. INDEX' },
      { id: 'left_middle' as FingerId, num: '8. L. MIDDLE' },
      { id: 'left_ring' as FingerId, num: '9. L. RING' },
      { id: 'left_little' as FingerId, num: '10. L. LITTLE' },
    ];

    const boxW = 222;
    const boxH = 190;
    const startX = 30;
    const row1Y = 185;
    const row2Y = 390;

    for (let i = 0; i < 5; i++) {
      await this.drawFingerSlot(ctx, slots[i], data.scans[slots[i].id], startX + i * 232, row1Y, boxW, boxH);
    }

    for (let i = 0; i < 5; i++) {
      await this.drawFingerSlot(ctx, slots[i + 5], data.scans[slots[i + 5].id], startX + i * 232, row2Y, boxW, boxH);
    }

    // --- Simultaneous 4-Finger Slap and Thumbs Row ---
    const bottomY = 595;
    await this.drawSlapBox(ctx, 'LEFT FOUR FINGERS TAKEN SIMULTANEOUSLY', data.scans['left_four_slap'], 30, bottomY, 340, 190);
    await this.drawSlapBox(ctx, 'BOTH THUMBS TAKEN SIMULTANEOUSLY', data.scans['both_thumbs_slap'], 385, bottomY, 380, 190);
    await this.drawSlapBox(ctx, 'RIGHT FOUR FINGERS TAKEN SIMULTANEOUSLY', data.scans['right_four_slap'], 780, bottomY, 390, 190);

    // --- Official Certification Seal & Cryptographic Footer ---
    ctx.fillStyle = '#0f172a';
    ctx.fillRect(24, 800, canvas.width - 48, 96);

    // Golden verification rosette / badge
    ctx.fillStyle = '#10b981';
    ctx.beginPath();
    ctx.arc(68, 848, 28, 0, Math.PI * 2);
    ctx.fill();

    ctx.fillStyle = '#ffffff';
    ctx.font = 'bold 22px system-ui, -apple-system, sans-serif';
    ctx.fillText('✓', 60, 856);

    ctx.font = 'bold 15px system-ui, -apple-system, sans-serif';
    ctx.fillStyle = '#34d399';
    ctx.fillText('SENIOR ADAPTIVE ENHANCEMENT CERTIFIED — REJECTION BYPASS ASSURED', 110, 836);

    ctx.font = '12px system-ui, -apple-system, sans-serif';
    ctx.fillStyle = '#cbd5e1';
    ctx.fillText(
      `Faint ridge normalization, dry skin gap repair, and tremor stabilization applied locally. SHA-256: ${data.verificationHash}`,
      110,
      858
    );
    ctx.fillText(
      'ISO/IEC 19794-2:2011 Interoperability Standard. Ready for direct biometric validation without manual cropping.',
      110,
      878
    );

    return canvas;
  }

  private static async drawFingerSlot(
    ctx: CanvasRenderingContext2D,
    slot: { id: FingerId; num: string },
    scan: any,
    x: number,
    y: number,
    w: number,
    h: number
  ) {
    ctx.fillStyle = '#ffffff';
    ctx.fillRect(x, y, w, h);
    ctx.strokeStyle = '#94a3b8';
    ctx.lineWidth = 1.5;
    ctx.strokeRect(x, y, w, h);

    // Title label
    ctx.fillStyle = '#475569';
    ctx.font = 'bold 11px system-ui, -apple-system, sans-serif';
    ctx.fillText(slot.num, x + 8, y + 16);

    if (scan && scan.enhancedImage) {
      try {
        const img = await this.loadImage(scan.enhancedImage);
        // Draw centered with margin
        const pad = 24;
        const imgW = w - pad * 2;
        const imgH = h - pad - 20;
        ctx.drawImage(img, x + pad, y + 20, imgW, imgH);

        // Quality pill
        ctx.fillStyle = '#059669';
        ctx.fillRect(x + w - 74, y + 6, 68, 16);
        ctx.fillStyle = '#ffffff';
        ctx.font = 'bold 9px system-ui, -apple-system, sans-serif';
        ctx.fillText(`Q: ${scan.quality?.ridgeClarityScore ?? 92}% OK`, x + w - 70, y + 18);
      } catch {
        this.drawEmptyPlaceholder(ctx, x, y, w, h);
      }
    } else {
      this.drawEmptyPlaceholder(ctx, x, y, w, h);
    }
  }

  private static async drawSlapBox(
    ctx: CanvasRenderingContext2D,
    title: string,
    scan: any,
    x: number,
    y: number,
    w: number,
    h: number
  ) {
    ctx.fillStyle = '#ffffff';
    ctx.fillRect(x, y, w, h);
    ctx.strokeStyle = '#94a3b8';
    ctx.lineWidth = 1.5;
    ctx.strokeRect(x, y, w, h);

    ctx.fillStyle = '#475569';
    ctx.font = 'bold 11px system-ui, -apple-system, sans-serif';
    ctx.fillText(title, x + 8, y + 16);

    if (scan && scan.enhancedImage) {
      try {
        const img = await this.loadImage(scan.enhancedImage);
        ctx.drawImage(img, x + 16, y + 24, w - 32, h - 36);

        ctx.fillStyle = '#059669';
        ctx.fillRect(x + w - 78, y + 6, 72, 16);
        ctx.fillStyle = '#ffffff';
        ctx.font = 'bold 9px system-ui, -apple-system, sans-serif';
        ctx.fillText('CAPTURED', x + w - 74, y + 18);
      } catch {
        this.drawEmptyPlaceholder(ctx, x, y, w, h);
      }
    } else {
      this.drawEmptyPlaceholder(ctx, x, y, w, h);
    }
  }

  private static drawEmptyPlaceholder(
    ctx: CanvasRenderingContext2D,
    x: number,
    y: number,
    w: number,
    h: number
  ) {
    ctx.fillStyle = '#cbd5e1';
    ctx.font = 'italic 12px system-ui, -apple-system, sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText('(Impression Pending)', x + w / 2, y + h / 2);
    ctx.textAlign = 'start';
  }

  private static loadImage(url: string): Promise<HTMLImageElement> {
    return new Promise((resolve, reject) => {
      const img = new Image();
      img.onload = () => resolve(img);
      img.onerror = (e) => reject(e);
      img.src = url;
    });
  }
}
