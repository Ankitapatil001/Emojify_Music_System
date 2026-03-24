import cv2
import numpy as np
import torch
import torch.nn as nn
import torchvision.transforms as transforms
import mediapipe as mp
from PIL import Image
import os
import pandas as pd
from googleapiclient.discovery import build

class EmotionCNN(nn.Module):
    def __init__(self, num_classes):
        super(EmotionCNN, self).__init__()
        self.conv1 = nn.Conv2d(1, 32, kernel_size=3)
        self.conv2 = nn.Conv2d(32, 64, kernel_size=3)
        self.conv3 = nn.Conv2d(64, 128, kernel_size=3)
        self.pool = nn.MaxPool2d(2, 2)
        self.dropout = nn.Dropout(0.25)
        self.fc1 = nn.Linear(128 * 4 * 4, 1024)
        self.fc2 = nn.Linear(1024, num_classes)
        self.relu = nn.ReLU()

    def forward(self, x):
        x = self.pool(self.relu(self.conv1(x)))
        x = self.dropout(x)
        x = self.pool(self.relu(self.conv2(x)))
        x = self.dropout(x)
        x = self.pool(self.relu(self.conv3(x)))
        x = self.dropout(x)
        x = x.view(-1, 128 * 4 * 4)
        x = self.relu(self.fc1(x))
        x = self.dropout(x)
        x = self.fc2(x)
        return x

class EmotionDetector:
    def __init__(self):
        self.emotions = ['Angry', 'Happy', 'Neutral', 'Sad', 'Surprise']
        self.model = EmotionCNN(len(self.emotions))
        
        # Load trained weights if available
        model_path = 'best_emotion_model.pth'
        if os.path.exists(model_path):
            self.model.load_state_dict(torch.load(model_path, map_location=torch.device('cpu')))
            self.model.eval()
        else:
            print("Warning: No trained model weights found. Please run train_emotion_model.py first.")
            
        self.mp_face_detection = mp.solutions.face_detection
        self.face_detection = self.mp_face_detection.FaceDetection(min_detection_confidence=0.5)
        
        # YouTube API configuration
        self.youtube = build('youtube', 'v3', 
                           developerKey='YOUR_YOUTUBE_API_KEY')  # Replace with your API key
        
        # Music recommendations per emotion
        self.music_keywords = {
            'Angry': ['calming music', 'relaxing songs'],
            'Happy': ['upbeat songs', 'party music'],
            'Neutral': ['ambient music', 'focus music'],
            'Sad': ['motivational songs', 'uplifting music'],
            'Surprise': ['exciting music', 'energetic songs']
        }
        
        self.transform = transforms.Compose([
            transforms.Grayscale(),
            transforms.Resize((48, 48)),
            transforms.ToTensor(),
        ])

    def train_model(self, dataset_path):
        # Set up training parameters
        criterion = nn.CrossEntropyLoss()
        optimizer = torch.optim.Adam(self.model.parameters(), lr=0.0001)
        
        # Training loop would go here
        # For now, we'll just print a message since we'll use pre-trained weights
        print("Note: Training functionality to be implemented. Using pre-trained weights.")

    def detect_emotion(self, frame):
        # Convert BGR to RGB
        rgb_frame = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
        results = self.face_detection.process(rgb_frame)
        
        if results.detections:
            for detection in results.detections:
                bboxC = detection.location_data.relative_bounding_box
                ih, iw, _ = frame.shape
                x, y, w, h = int(bboxC.xmin * iw), int(bboxC.ymin * ih), \
                            int(bboxC.width * iw), int(bboxC.height * ih)
                
                # Extract and process face region
                face_region = frame[y:y+h, x:x+w]
                if face_region.size == 0:
                    continue
                    
                # Convert to PIL Image
                pil_image = Image.fromarray(cv2.cvtColor(face_region, cv2.COLOR_BGR2RGB))
                
                # Transform image
                input_tensor = self.transform(pil_image)
                input_batch = input_tensor.unsqueeze(0)
                
                # Get prediction
                with torch.no_grad():
                    output = self.model(input_batch)
                    _, predicted = torch.max(output, 1)
                    emotion = self.emotions[predicted.item()]
                
                # Draw rectangle and emotion label
                cv2.rectangle(frame, (x, y), (x+w, y+h), (0, 255, 0), 2)
                cv2.putText(frame, emotion, (x, y-10), cv2.FONT_HERSHEY_SIMPLEX, 0.9, (0, 255, 0), 2)
                
                return emotion
        
        return None

    def get_music_recommendations(self, emotion):
        if emotion not in self.emotions:
            return []

        recommendations = []
        for keyword in self.music_keywords[emotion]:
            request = self.youtube.search().list(
                part="snippet",
                maxResults=5,
                q=keyword,
                type="video",
                videoCategoryId="10"  # Music category
            )
            response = request.execute()

            for item in response['items']:
                video_id = item['id']['videoId']
                title = item['snippet']['title']
                recommendations.append({
                    'title': title,
                    'url': f'https://www.youtube.com/watch?v={video_id}'
                })

        return recommendations

def main():
    detector = EmotionDetector()
    
    # Note: Training is not implemented yet, would normally load pre-trained weights here
    dataset_path = '../images'
    detector.train_model(dataset_path)

    cap = cv2.VideoCapture(0)

    while True:
        ret, frame = cap.read()
        if not ret:
            break

        emotion = detector.detect_emotion(frame)
        
        if emotion:
            recommendations = detector.get_music_recommendations(emotion)
            print(f"\nDetected Emotion: {emotion}")
            print("Music Recommendations:")
            for i, rec in enumerate(recommendations, 1):
                print(f"{i}. {rec['title']}")
                print(f"   URL: {rec['url']}")

        cv2.imshow('Emotion Detection', frame)
        
        if cv2.waitKey(1) & 0xFF == ord('q'):
            break

    cap.release()
    cv2.destroyAllWindows()

if __name__ == "__main__":
    main() 