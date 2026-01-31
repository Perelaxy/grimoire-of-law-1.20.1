# Quick Start Guide - Protection Contract Mod

## Testing the Mod

### Step 1: Get the Contract Item
In creative mode:
- Open creative inventory (E)
- Go to the "Tools" tab
- Find "Protection Contract" item
- Take it to your inventory

OR use command:
```
/give @s grimoire_of_law:contract
```

### Step 2: Create a Contract (Easy Way - For Testing)

1. Hold the contract in your hand
2. Right-click to open the contract UI (book interface)
3. Note it shows "Not Set" for killer and target
4. Close the UI

5. Run this command (replace names):
```
/contract create YourName TargetName 2
```
This creates a contract where YourName is the killer and TargetName is the target.
If the killer kills the target, they lose 2 hearts permanently.

### Step 3: Sign the Contract (Testing)

**Quick way for testing (forcesign):**
1. Hold the contract in your hand
2. Run: `/contract forcesign`
3. The contract is now fully signed and active!

**Normal way (both players must sign):**
1. Give contract to the killer player
2. Killer holds it and runs: `/contract sign`
3. Give contract to the target player  
4. Target holds it and runs: `/contract sign`
5. Contract is now active!

### Step 4: Test Contract Enforcement

1. Make sure the signed contract is in SOMEONE's inventory (doesn't matter who)
2. Have the killer player kill the target player
3. You'll see messages:
   - Killer sees: "You violated the protection contract! You permanently lost 2 hearts!"
   - Target sees: "The protection contract was enforced!"
4. Check the killer's health bar - they now have 2 fewer hearts permanently!

### Step 5: View Contract Status

At any time:
1. Hold the contract
2. Right-click to open the book UI
3. See who signed, what the penalty is, if it's active

## Command Reference

```bash
# Create a contract (requires OP level 2)
/contract create <killer> <target> [hearts]
# Example: /contract create Alice Bob 3

# Sign a contract (any player mentioned in contract)
# Must be holding the contract
/contract sign

# Force sign a contract (for testing, requires OP level 2)
# Must be holding the contract  
/contract forcesign
```

## Common Issues

**"You must be holding a contract!"**
- Make sure you have the contract item in your main hand (not offhand)

**Contract not enforcing**
- Check both players signed it (open UI to verify)
- Make sure contract is in SOMEONE's inventory (doesn't have to be killer or target)
- Verify the names match exactly (case-sensitive)

**Missing texture (purple/black checkered item)**
- You need to add a texture file: `src/main/resources/assets/grimoire_of_law/textures/item/contract.png`
- For testing, you can copy Minecraft's paper.png

## Example Full Test

```bash
# 1. Give yourself a contract
/give @s grimoire_of_law:contract

# 2. Create contract where you will kill Steve
/contract create @s Steve 3

# 3. Hold contract and force sign it
/contract forcesign

# 4. Kill Steve
# Result: You lose 3 hearts permanently!
```

## Tips

- Heart loss is PERMANENT - it persists through death/respawn
- You can have multiple contracts active
- Contracts stack - violate 3 contracts with 2 heart penalties = lose 6 hearts total
- The contract doesn't need to be held when the kill happens
- Anyone can hold the contract - it just needs to exist somewhere

## Building the Mod

```bash
./gradlew build
```

The mod JAR will be in `build/libs/`

## Before First Build

Make sure you have:
1. Java 17 or higher installed
2. Fabric API in your mods folder (when testing)
3. Created the texture file (optional, but recommended)

Enjoy your protection contracts! 📜⚖️
