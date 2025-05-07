<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Reset Your Password</title>
    <!-- UI Kit CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.16.26/dist/css/uikit.min.css" />
    <style>
        body {
            background-color: #f8f8f8;
            height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
        }
        .reset-card {
            max-width: 500px;
            width: 90%;
            border-radius: 8px;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
        }
        .form-header {
            text-align: center;
            margin-bottom: 30px;
        }
        .lock-icon {
            background-color: #f0f0f0;
            width: 80px;
            height: 80px;
            border-radius: 50%;
            display: flex;
            justify-content: center;
            align-items: center;
            margin: 0 auto 20px;
        }
        .password-requirements {
            font-size: 14px;
            color: #666;
        }
        .password-requirements ul {
            padding-left: 20px;
        }
    </style>
</head>
<body>
<div class="reset-card uk-card uk-card-default uk-card-body uk-animation-slide-bottom-small">
    <div class="form-header">
        <div class="lock-icon">
            <span uk-icon="icon: lock; ratio: 2"></span>
        </div>
        <h2 class="uk-card-title">Create New Password</h2>
        <p class="uk-text-meta">Please enter a new password for your account</p>
    </div>

    <form action="processReset.jsp" method="post">
        <div class="uk-margin">
            <label class="uk-form-label" for="new-password">New Password</label>
            <div class="uk-form-controls">
                <input class="uk-input" id="new-password" type="password" placeholder="Enter new password" required>
            </div>
        </div>

        <div class="uk-margin">
            <label class="uk-form-label" for="confirm-password">Confirm Password</label>
            <div class="uk-form-controls">
                <input class="uk-input" id="confirm-password" type="password" placeholder="Confirm new password" required>
            </div>
        </div>

        <div class="uk-margin password-requirements">
            <p>Your password must:</p>
            <ul>
                <li>Be at least 8 characters long</li>
                <li>Include at least one uppercase letter</li>
                <li>Include at least one number</li>
                <li>Include at least one special character</li>
            </ul>
        </div>

        <div class="uk-margin">
            <button class="uk-button uk-button-primary uk-width-1-1" type="submit">Reset Password</button>
        </div>

        <div class="uk-text-center uk-margin">
            <a href="login.jsp" class="uk-link-text">Back to Login</a>
        </div>
    </form>
</div>

<!-- UI Kit JS -->
<script src="https://cdn.jsdelivr.net/npm/uikit@3.16.26/dist/js/uikit.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/uikit@3.16.26/dist/js/uikit-icons.min.js"></script>
</body>
</html>