import bpy

# This script is a helper for Blender to configure a 3D character before exporting to Unity
# Run this inside Blender's scripting tab.

def setup_character_export():
    # Example: Ensure all objects have scale applied
    bpy.ops.object.select_all(action='SELECT')
    bpy.ops.object.transform_apply(location=False, rotation=True, scale=True)
    
    print("Scale and Rotation applied to all objects.")
    
    # Define export path
    export_path = bpy.path.abspath("//Aurora.fbx")
    
    # Export FBX with settings optimized for Unity
    bpy.ops.export_scene.fbx(
        filepath=export_path,
        use_selection=False,
        global_scale=1.0,
        apply_unit_scale=True,
        apply_scale_options='FBX_SCALE_ALL',
        bake_space_transform=True,
        object_types={'ARMATURE', 'MESH'},
        use_mesh_modifiers=True,
        mesh_smooth_type='FACE',
        add_leaf_bones=False,
        bake_anim=True,
        bake_anim_use_all_bones=True,
        bake_anim_use_nla_strips=True,
        bake_anim_use_all_actions=True,
        bake_anim_force_startend_keying=True,
        bake_anim_step=1.0
    )
    
    print(f"Exported successfully to {export_path}")

if __name__ == "__main__":
    setup_character_export()
