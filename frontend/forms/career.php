<?php
ini_set('display_errors', 1);
ini_set('display_startup_errors', 1);
error_reporting(E_ALL);

$errors = [];
$success_message = '';

$nom = $_POST['nom'] ?? '';
$email = $_POST['email'] ?? '';
$telephone = $_POST['telephone'] ?? '';
$poste_souhaite = $_POST['poste_souhaite'] ?? 'RH';
$message = $_POST['message'] ?? '';
$cv_file_name_display = 'No file chosen';

if ($_SERVER["REQUEST_METHOD"] == "POST") {
    $nom = htmlspecialchars(trim($_POST['nom']));
    $email = htmlspecialchars(trim($_POST['email']));
    $telephone = htmlspecialchars(trim($_POST['telephone']));
    $poste_souhaite = htmlspecialchars(trim($_POST['poste_souhaite']));
    $message = htmlspecialchars(trim($_POST['message']));

    if (empty($nom)) {
        $errors[] = "Name is required.";
    }

    if (empty($email)) {
        $errors[] = "E-Mail is required.";
    } elseif (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
        $errors[] = "Invalid E-Mail format.";
    }

    $allowed_positions = ['RH', 'Developpeur', 'Designer', 'Marketing', 'Chef de Projet', 'Commercial'];
    if (!in_array($poste_souhaite, $allowed_positions)) {
        $errors[] = "Invalid desired position selected.";
    }

    $cv_file = $_FILES['cv'] ?? null;
    $upload_dir = 'uploads/';
    $cv_saved_path = '';

    if (!is_dir($upload_dir)) {
        if (!mkdir($upload_dir, 0755, true)) {
            $errors[] = "Failed to create uploads directory. Please check server permissions.";
        }
    }

    if ($cv_file && $cv_file['error'] == UPLOAD_ERR_OK) {
        $allowed_extensions = ['pdf', 'doc', 'docx'];
        $file_extension = strtolower(pathinfo($cv_file['name'], PATHINFO_EXTENSION));

        if (!in_array($file_extension, $allowed_extensions)) {
            $errors[] = "Only PDF, DOC, and DOCX files are allowed for CV.";
        } elseif ($cv_file['size'] > 5 * 1024 * 1024) {
            $errors[] = "CV file size must be less than 5MB.";
        } else {
            $cv_file_name_display = htmlspecialchars($cv_file['name']);
            $unique_file_name = uniqid('cv_') . '.' . $file_extension;
            $target_file_path = $upload_dir . $unique_file_name;

            if (move_uploaded_file($cv_file['tmp_name'], $target_file_path)) {
                $cv_saved_path = $target_file_path;
            } else {
                $errors[] = "Failed to move uploaded CV file. Error code: " . $cv_file['error'];
            }
        }
    } elseif ($cv_file && $cv_file['error'] != UPLOAD_ERR_NO_FILE) {
        switch ($cv_file['error']) {
            case UPLOAD_ERR_INI_SIZE:
            case UPLOAD_ERR_FORM_SIZE:
                $errors[] = "Uploaded file exceeds maximum size.";
                break;
            case UPLOAD_ERR_PARTIAL:
                $errors[] = "File upload was interrupted.";
                break;
            case UPLOAD_ERR_NO_TMP_DIR:
                $errors[] = "Missing a temporary folder for uploads.";
                break;
            case UPLOAD_ERR_CANT_WRITE:
                $errors[] = "Failed to write file to disk.";
                break;
            case UPLOAD_ERR_EXTENSION:
                $errors[] = "A PHP extension stopped the file upload.";
                break;
            default:
                $errors[] = "An unknown file upload error occurred.";
                break;
        }
    }

    if (empty($errors)) {
        $success_message = "Application submitted successfully!";

        $nom = $email = $telephone = $message = '';
        $poste_souhaite = 'RH';
        $cv_file_name_display = 'No file chosen';

    }
}
?>