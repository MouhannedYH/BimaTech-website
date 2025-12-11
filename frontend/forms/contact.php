<?php
/**
 * Formulaire de contact amélioré avec validation et envoi vers friaahadil@gmail.com
 */

// Autoriser les requêtes CORS (important pour le développement)
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, X-Requested-With");

// Répondre aux requêtes OPTIONS pour CORS
if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit();
}

// Adresse email de réception
$receiving_email_address = 'friaahadil@gmail.com';

// Vérification des données POST
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    // Récupération des données
    $input = json_decode(file_get_contents('php://input'), true) ?? $_POST;

    // Validation des champs
    $errors = [];
    $name = trim($input['name'] ?? '');
    $email = trim($input['email'] ?? '');
    $subject = trim($input['subject'] ?? '');
    $message = trim($input['message'] ?? '');

    if (empty($name)) $errors[] = 'Le nom complet est requis';
    if (empty($email)) $errors[] = 'L\'adresse email est requise';
    elseif (!filter_var($email, FILTER_VALIDATE_EMAIL)) $errors[] = 'L\'adresse email n\'est pas valide';
    if (empty($subject)) $errors[] = 'Le sujet est requis';
    if (empty($message)) $errors[] = 'Le message est requis';

    if (empty($errors)) {
        // Headers pour l'email
        $headers = [
            "From: $name <$email>",
            "Reply-To: $email",
            "MIME-Version: 1.0",
            "Content-Type: text/html; charset=UTF-8",
            "X-Mailer: PHP/" . phpversion()
        ];

        // Construction du corps du message
        $email_body = "<html><body>
            <h2>Nouveau message de contact</h2>
            <p><strong>De:</strong> $name</p>
            <p><strong>Email:</strong> $email</p>
            <p><strong>Sujet:</strong> $subject</p>
            <p><strong>Message:</strong></p>
            <p>".nl2br(htmlspecialchars($message))."</p>
        </body></html>";

        // Envoi de l'email
        $mail_sent = mail(
            $receiving_email_address,
            $subject,
            $email_body,
            implode("\r\n", $headers)
        );

        if ($mail_sent) {
            echo json_encode(['success' => true, 'message' => 'Message envoyé avec succès à ' . $receiving_email_address]);
        } else {
            echo json_encode(['success' => false, 'message' => 'Échec de l\'envoi. Veuillez vérifier votre configuration SMTP.']);
        }
    } else {
        echo json_encode(['success' => false, 'errors' => $errors]);
    }
} else {
    echo json_encode(['success' => false, 'message' => 'Seules les requêtes POST sont acceptées']);
}
?>
