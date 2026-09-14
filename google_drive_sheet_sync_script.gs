/**
 * =========================================================================
 * MARGDARSH: LIVE CANDIDATE LEAD TRACKER & AUTO-UPDATING GOOGLE SHEET
 * =========================================================================
 * 
 * Synchronizes new candidate registrations, psychometric answers, stream recommendations,
 * suggested top careers, and payment verification directly into Google Drive.
 *
 * HOW TO SET UP ON GOOGLE DRIVE (Takes 1-2 minutes):
 * --------------------------------------------------
 * 1. Open Google Drive (https://drive.google.com)
 * 2. Click "+ New" -> "Google Sheets" (or open an existing Excel/Google Sheet)
 * 3. In the top menu, go to: Extensions -> Apps Script
 * 4. Select all existing text, delete it, and paste this entire file.
 * 5. Run the "setupSheetHeaders" function from the top toolbar once to style your columns.
 * 6. Click "Deploy" (top right) -> "New deployment"
 *    - Select type: "Web app" (click gear icon next to 'Select type')
 *    - Description: "MargDarsh Live Sync"
 *    - Execute as: "Me" (your Google account)
 *    - Who has access: "Anyone"
 * 7. Click "Deploy", grant permissions, and copy the Web App URL!
 * 8. In MargDarsh app: Paste this Web App URL in "Live Google Sheet & ntfy Sync" dashboard.
 *
 * AUTOMATIC POLLING FROM NTFY (Optional No-Code Alternative):
 * ----------------------------------------------------------
 * If you prefer zero app configuration, set a Google Apps Script time trigger:
 * - Go to Triggers (clock icon on the left of Apps Script) -> "Add Trigger"
 * - Choose function: "syncFromNtfy"
 * - Event source: "Time-driven" -> "Minutes timer" -> "Every 5 minutes"
 * It will continuously poll https://ntfy.sh/margdarsh_leads_cpulkit410 and log candidates!
 */

function setupSheetHeaders() {
  var sheet = SpreadsheetApp.getActiveSpreadsheet().getActiveSheet();
  var headers = [
    "Timestamp",
    "Reference ID",
    "Stage / Event",
    "Student Name",
    "WhatsApp / Phone",
    "Gmail",
    "Class",
    "School",
    "City",
    "Parent Name",
    "Best Recommended Stream",
    "Top Careers / Jobs",
    "Answers / Choices Summary",
    "Payment / UTR Status"
  ];
  sheet.getRange(1, 1, 1, headers.length).setValues([headers]);
  sheet.getRange(1, 1, 1, headers.length)
    .setFontWeight("bold")
    .setBackground("#002B66")
    .setFontColor("#FFFFFF");
  sheet.setFrozenRows(1);
}

// 1. Direct Webhook: Called instantly by the MargDarsh app whenever a candidate acts
function doPost(e) {
  try {
    var sheet = SpreadsheetApp.getActiveSpreadsheet().getActiveSheet();
    if (sheet.getLastRow() === 0) {
      setupSheetHeaders();
    }
    
    var data = JSON.parse(e.postData.contents);
    var timestamp = data.Timestamp || data.timestamp || data.time || new Date().toLocaleString("en-IN", { timeZone: "Asia/Kolkata" });
    var refId = data.Reference_ID || data.Reference || data.ref || data.reference_id || "MD-" + Math.floor(100000 + Math.random() * 900000);
    var group = data.Group || data.Stage || data.stage || data.event || "Full Assessment Dossier";
    var studentName = data.Student_Name || data.student_name || data.Name || data.name || "";
    var phone = data.WhatsApp_Number || data.whatsapp_number || data.Phone || data.phone || "";
    var email = data.Gmail || data.gmail || data.Email || data.email || "";
    var studentClass = data.Class || data.class || data.grade || "";
    var school = data.School || data.school || data.school_name || "";
    var city = data.City || data.city || "";
    var parentName = data.Parent_Name || data.parent_name || data.parent || "";
    var bestStream = data.Best_Recommended_Stream || data.recommended_stream || data.best_stream || data.stream || "";
    var topJobs = data.Top_Suggested_Jobs || data.top_careers || data.top_jobs || data.careers || "";
    var answersSummary = data.Answers_Summary || data.answers_summary || data.Parent_Answers_Summary || data.answers || "";
    var payment = data.Amount ? (data.Amount.toString().startsWith("₹") ? data.Amount : "₹" + data.Amount + " | UTR: " + (data.UTR_Ref_Number || data.utr || "Confirmed")) : (data.Payment_Status || data.payment_status || "Free Assessment Verified");

    sheet.appendRow([
      timestamp,
      refId,
      group,
      studentName,
      phone,
      email,
      studentClass,
      school,
      city,
      parentName,
      bestStream,
      topJobs,
      answersSummary,
      payment
    ]);

    return ContentService.createTextOutput(JSON.stringify({
      status: "success",
      row: sheet.getLastRow(),
      ref: refId
    })).setMimeType(ContentService.MimeType.JSON);
  } catch (err) {
    return ContentService.createTextOutput(JSON.stringify({
      status: "error",
      message: err.toString()
    })).setMimeType(ContentService.MimeType.JSON);
  }
}

// 2. Automated ntfy Poller: Pulls all messages directly from ntfy.sh and appends to Google Sheet
function syncFromNtfy() {
  var topic = "margdarsh_leads_cpulkit410";
  var url = "https://ntfy.sh/" + topic + "/json?poll=1&since=all";
  
  try {
    var response = UrlFetchApp.fetch(url, { muteHttpExceptions: true });
    if (response.getResponseCode() !== 200) return;
    
    var lines = response.getContentText().split("\n");
    var sheet = SpreadsheetApp.getActiveSpreadsheet().getActiveSheet();
    if (sheet.getLastRow() === 0) setupSheetHeaders();

    var existingData = sheet.getDataRange().getValues();
    var existingRefs = {};
    for (var i = 1; i < existingData.length; i++) {
      var rowRef = existingData[i][1];
      if (rowRef) existingRefs[rowRef] = true;
    }

    lines.forEach(function(line) {
      if (!line || !line.trim()) return;
      try {
        var msg = JSON.parse(line);
        if (msg.event === "message") {
          var title = msg.title || "";
          var body = msg.message || "";
          
          var name = (body.match(/(?:Student Name|• Student Name|• Student): ([^\n]+)/i) || [])[1] || "";
          var phone = (body.match(/(?:Phone|WhatsApp)[^:]*: ([^\n]+)/i) || [])[1] || "";
          var email = (body.match(/Gmail: ([^\n]+)/i) || [])[1] || "";
          var parentName = (body.match(/(?:Parent\/Guardian|• Parent): ([^\n]+)/i) || [])[1] || "";
          var studentClass = (body.match(/Class: ([^\n]+)/i) || [])[1] || "";
          var schoolCity = (body.match(/School & City: ([^\n]+)/i) || [])[1] || "";
          var school = "";
          var city = "";
          if (schoolCity) {
            var parts = schoolCity.split(",");
            school = (parts[0] || "").trim();
            city = (parts[1] || "").trim();
          }
          var ref = (body.match(/Ref: ([^\n]+)/i) || [])[1] || ("NTFY-" + msg.id);
          var stream = (body.match(/BEST RECOMMENDED STREAM:\s*•\s*([^\n\()]+)/i) || [])[1] || "";
          var topJobs = (body.match(/TOP SUGGESTED JOBS[^:]*:\n([\s\S]*?)(?:\n\n|$)/i) || [])[1] || "";
          var answersSummary = (body.match(/ANSWERS:\n([\s\S]*?)(?:\n\n|$)/i) || [])[1] || 
                               (body.match(/PARENT CHOICES:\n([\s\S]*?)(?:\n\n|$)/i) || [])[1] || "";
          
          var payment = "";
          var amountMatch = body.match(/• Amount: ₹?([^\n]+)/i);
          var utrMatch = body.match(/• UTR \/ Ref No: ([^\n]+)/i);
          if (amountMatch) {
            payment = "₹" + amountMatch[1] + (utrMatch ? " | UTR: " + utrMatch[1] : "");
          }

          if (!existingRefs[ref]) {
            existingRefs[ref] = true;
            sheet.appendRow([
              new Date(msg.time * 1000).toLocaleString("en-IN", { timeZone: "Asia/Kolkata" }),
              ref,
              title,
              name,
              phone,
              email,
              studentClass,
              school,
              city,
              parentName,
              stream.trim(),
              topJobs.trim(),
              answersSummary.trim() || body.substring(0, 300),
              payment
            ]);
          }
        }
      } catch (e) {}
    });
  } catch (err) {
    Logger.log("Error pulling from ntfy: " + err);
  }
}
