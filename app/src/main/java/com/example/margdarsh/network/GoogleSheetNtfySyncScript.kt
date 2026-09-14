package com.example.margdarsh.network

object GoogleSheetNtfySyncScript {

    const val GOOGLE_APPS_SCRIPT_CODE = """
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

// 1. Direct Webhook Receiver: Called by the MargDarsh app whenever a candidate registers, answers, gets stream, or pays
function doPost(e) {
  try {
    var sheet = SpreadsheetApp.getActiveSpreadsheet().getActiveSheet();
    if (sheet.getLastRow() === 0) {
      setupSheetHeaders();
    }
    
    var data = JSON.parse(e.postData.contents);
    var timestamp = data.Timestamp || new Date().toLocaleString("en-IN", { timeZone: "Asia/Kolkata" });
    var refId = data.Reference_ID || data.Reference || "MD-" + Math.floor(100000 + Math.random() * 900000);
    var group = data.Group || data.Stage || "Candidate Event";
    var studentName = data.Student_Name || data.Name || "";
    var phone = data.WhatsApp_Number || data.Phone || "";
    var email = data.Gmail || data.Email || "";
    var studentClass = data.Class || "";
    var school = data.School || "";
    var city = data.City || "";
    var parentName = data.Parent_Name || "";
    var bestStream = data.Best_Recommended_Stream || "";
    var topJobs = data.Top_Suggested_Jobs || "";
    var answersSummary = data.Answers_Summary || data.Parent_Answers_Summary || "";
    var payment = data.Amount ? ("₹" + data.Amount + " | UTR: " + (data.UTR_Ref_Number || "Confirmed")) : "";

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
"""
}
