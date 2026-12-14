/**
 * ScentGuard Firebase Cloud Functions (v2)
 * Automatic Google Sign-In Security Email Notification
 */

const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { defineSecret } = require("firebase-functions/params");
const admin = require("firebase-admin");
const { Resend } = require("resend");

admin.initializeApp();

// Define secret for Resend API key securely via Firebase Secret Manager
const resendApiKey = defineSecret("RESEND_API_KEY");

exports.sendGoogleSignInNotification = onCall(
    { secrets: [resendApiKey] },
    async (request) => {
      // 1. Verify caller authentication
      if (!request.auth) {
        throw new HttpsError(
            "unauthenticated",
            "The function must be called while authenticated."
        );
      }

      const uid = request.auth.uid;
      const token = request.auth.token;

      // 2. Verify that the user authenticated using Google provider ('google.com')
      const firebaseProviders = token.firebase && token.firebase.sign_in_provider;
      const identities = token.firebase && token.firebase.identities;
      const isGoogleProvider =
        firebaseProviders === "google.com" ||
        (identities && identities["google.com"]);

      if (!isGoogleProvider) {
        throw new HttpsError(
            "permission-denied",
            "Google Sign-In provider verification failed."
        );
      }

      // 3. Obtain recipient email and name securely from Firebase Admin SDK user record
      const userRecord = await admin.auth().getUser(uid);
      const email = userRecord.email;
      const displayName = userRecord.displayName || "Valued User";

      if (!email) {
        throw new HttpsError(
            "invalid-argument",
            "No verified email associated with this user account."
        );
      }

      // 4. Generate timestamp server-side
      const timestamp = new Date().toUTCString();

      // 5. Send HTML email via Resend API
      const resend = new Resend(resendApiKey.value());

      const htmlContent = `
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="utf-8">
          <title>Security Alert</title>
          <style>
            body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif; background-color: #f4f6f8; margin: 0; padding: 0; }
            .container { max-width: 600px; margin: 40px auto; background: #ffffff; border-radius: 16px; overflow: hidden; box-shadow: 0 4px 12px rgba(0,0,0,0.05); }
            .header { background-color: #006D3B; color: #ffffff; padding: 32px; text-align: center; }
            .header h1 { margin: 0; font-size: 24px; font-weight: 700; }
            .content { padding: 32px; color: #1a1a1a; line-height: 1.6; }
            .details { background: #e8f5e9; border-left: 4px solid #006D3B; padding: 16px; border-radius: 8px; margin: 24px 0; }
            .details ul { margin: 0; padding-left: 20px; }
            .footer { padding: 24px 32px; background: #f8f9fa; text-align: center; font-size: 13px; color: #6c757d; }
          </style>
        </head>
        <body>
          <div class="container">
            <div class="header">
              <h1>ScentGuard Security</h1>
            </div>
            <div class="content">
              <p>Hello, <strong>${displayName}</strong>!</p>
              <p>We noticed a successful sign-in to your ScentGuard account using Google.</p>
              <div class="details">
                <p style="margin-top: 0; font-weight: bold; color: #006D3B;">Sign-in Details:</p>
                <ul>
                  <li><strong>Account:</strong> ${email}</li>
                  <li><strong>Sign-in method:</strong> Google</li>
                  <li><strong>Application:</strong> ScentGuard</li>
                  <li><strong>Date and time:</strong> ${timestamp}</li>
                </ul>
              </div>
              <p>If this was you, no further action is required.</p>
              <p>If you don't recognize this activity, we recommend reviewing your account security immediately.</p>
              <p style="margin-top: 32px;">Thank you,<br><strong>ScentGuard Security Team</strong></p>
            </div>
            <div class="footer">
              <p>&copy; ${new Date().getFullYear()} ScentGuard. All rights reserved.</p>
            </div>
          </div>
        </body>
        </html>
      `;

      try {
        const data = await resend.emails.send({
          from: "ScentGuard Security <security@scentguard.app>",
          to: [email],
          subject: "Security Alert: New Sign-In to Your ScentGuard Account",
          html: htmlContent,
        });
        console.log("Email sent successfully:", data);
        return { success: true, messageId: data.id };
      } catch (error) {
        console.error("Failed to send email via Resend:", error);
        throw new HttpsError("internal", "Failed to send security notification email.");
      }
    }
);
