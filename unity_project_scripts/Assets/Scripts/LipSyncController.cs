using UnityEngine;

public class LipSyncController : MonoBehaviour
{
    [Header("BlendShape Settings")]
    public SkinnedMeshRenderer faceMesh;
    
    // Assuming standard ARKit blendshape names or similar
    public string jawOpenBlendShape = "jawOpen";
    public string mouthSmileBlendShape = "mouthSmile";
    public string mouthPuckerBlendShape = "mouthPucker";
    
    private int jawOpenIndex;
    private int mouthSmileIndex;
    private int mouthPuckerIndex;

    [Header("Audio")]
    public AudioSource audioSource;
    public float sensitivity = 100f;

    private float[] audioSamples = new float[256];

    void Start()
    {
        if (faceMesh != null)
        {
            jawOpenIndex = faceMesh.sharedMesh.GetBlendShapeIndex(jawOpenBlendShape);
            mouthSmileIndex = faceMesh.sharedMesh.GetBlendShapeIndex(mouthSmileBlendShape);
            mouthPuckerIndex = faceMesh.sharedMesh.GetBlendShapeIndex(mouthPuckerBlendShape);
        }
    }

    void Update()
    {
        if (audioSource != null && audioSource.isPlaying && faceMesh != null)
        {
            audioSource.GetSpectrumData(audioSamples, 0, FFTWindow.Rectangular);
            
            // Simple amplitude based jaw opening
            float sum = 0f;
            for (int i = 0; i < audioSamples.Length; i++)
            {
                sum += audioSamples[i];
            }
            float averageVolume = sum / audioSamples.Length;
            float jawOpenWeight = averageVolume * sensitivity * 100f;
            
            jawOpenWeight = Mathf.Clamp(jawOpenWeight, 0f, 100f);

            // Apply to blendshape
            if (jawOpenIndex != -1)
            {
                // Smooth the transition
                float currentWeight = faceMesh.GetBlendShapeWeight(jawOpenIndex);
                faceMesh.SetBlendShapeWeight(jawOpenIndex, Mathf.Lerp(currentWeight, jawOpenWeight, Time.deltaTime * 15f));
            }
        }
        else if (faceMesh != null && jawOpenIndex != -1)
        {
            // Reset mouth if not playing
            float currentWeight = faceMesh.GetBlendShapeWeight(jawOpenIndex);
            faceMesh.SetBlendShapeWeight(jawOpenIndex, Mathf.Lerp(currentWeight, 0f, Time.deltaTime * 10f));
        }
    }

    // Call this from a network script or backend listener to trigger emotions
    public void SetEmotion(string emotion)
    {
        if (faceMesh == null) return;

        // Reset
        if (mouthSmileIndex != -1) faceMesh.SetBlendShapeWeight(mouthSmileIndex, 0);
        if (mouthPuckerIndex != -1) faceMesh.SetBlendShapeWeight(mouthPuckerIndex, 0);

        switch (emotion.ToLower())
        {
            case "happy":
                if (mouthSmileIndex != -1) faceMesh.SetBlendShapeWeight(mouthSmileIndex, 70f);
                break;
            case "sad":
                if (mouthPuckerIndex != -1) faceMesh.SetBlendShapeWeight(mouthPuckerIndex, 30f);
                break;
        }
    }
}
