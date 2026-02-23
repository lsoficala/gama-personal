
// Código para Google Apps Script (Copiar y pegar en script.google.com)

function doPost(e) {
  try {
    // Nombre de la carpeta donde se guardarán los archivos
    var folderName = "Gama_Sync_Exports";
    
    // El nombre del archivo viene del parámetro 'device_id' enviado por la App
    var fileName = e.parameter.device_id || "upload_" + new Date().getTime() + ".csv";
    
    var folder, folders = DriveApp.getFoldersByName(folderName);
    
    // Si la carpeta no existe, la crea
    if (folders.hasNext()) {
      folder = folders.next();
    } else {
      folder = DriveApp.createFolder(folderName);
    }
    
    // Crea el archivo CSV a partir del contenido recibido
    var blob = Utilities.newBlob(e.postData.contents, "text/csv", fileName);
    folder.createFile(blob);
    
    return ContentService.createTextOutput("SUCCESS").setMimeType(ContentService.MimeType.TEXT);
  } catch (err) {
    return ContentService.createTextOutput("ERROR: " + err.toString()).setMimeType(ContentService.MimeType.TEXT);
  }
}
