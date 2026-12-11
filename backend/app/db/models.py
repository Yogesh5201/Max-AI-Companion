from sqlalchemy import Column, Integer, String, Text, DateTime
from sqlalchemy.sql import func
from .database import Base

class UserProfile(Base):
    __tablename__ = "user_profile"
    
    id = Column(Integer, primary_key=True, index=True)
    name = Column(String, default="User")
    preferences = Column(Text, default="{}") # Store as JSON string

class ConversationHistory(Base):
    __tablename__ = "conversation_history"
    
    id = Column(Integer, primary_key=True, index=True)
    role = Column(String) # 'user' or 'aurora'
    content = Column(Text)
    timestamp = Column(DateTime(timezone=True), server_default=func.now())

class LongTermMemory(Base):
    __tablename__ = "long_term_memory"
    
    id = Column(Integer, primary_key=True, index=True)
    memory_key = Column(String, index=True)
    memory_value = Column(Text)
    created_at = Column(DateTime(timezone=True), server_default=func.now())
