📱 Face Detection App

The Face Detection App is a real-time Android application built with CameraX, Jetpack Compose, and Google ML Kit. It uses the device camera to detect human faces and draw bounding boxes around them directly on the camera preview.

✨ Features

🔍 Real-time face detection using ML Kit.

📸 CameraX integration for smooth camera preview.

🎨 Jetpack Compose UI with live overlay drawing.

🔄 Front and back camera switching.

⚡ Optimized image analysis with background thread processing.

🎯 Accurate face bounding box mapping aligned with the preview.

🛠️ Tech Stack

Kotlin – Primary programming language.

Jetpack Compose – Modern declarative UI.

CameraX – Camera preview and image analysis.

Google ML Kit Face Detection – Real-time face detection API.

Coroutines – For background processing.

🚀 How it works

Opens the camera using CameraX.

Analyzes frames in real-time with ImageAnalysis.

Passes each frame to ML Kit Face Detection.

Maps detected face bounding boxes to the preview screen.

Draws bounding rectangles around detected faces using Compose Canvas.
