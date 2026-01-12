const INTERESTS = [
    'Music', 'Movies', 'Sports', 'Reading', 'Travel', 
    'Gaming', 'Coding', 'Cooking', 'Art', 'Photography',
    'Fashion', 'Fitness', 'Tech', 'Pets', 'Outdoors'
];

let avatarFileToUpload = null;

document.addEventListener('DOMContentLoaded', async () => {
    
    const showToast = (message, type = 'error') => {
        if (window.Toastify) {
            Toastify({
                text: message,
                duration: 2000,
                gravity: 'bottom',
                position: 'right',
                stopOnFocus: true,
                style: { background: type === 'error' ? '#dc3545' : '#5887FF', borderRadius: "8px", boxShadow: "0 4px 12px rgba(0,0,0,0.15)" }
            }).showToast();
        } else {
            alert(message);
        }
    };

    const token = localStorage.getItem('token');
    if (!token) {
        window.location.href = 'index.html';
        return;
    }

    const interestsContainer = document.getElementById('interestsContainer');
    const avatarInput = document.getElementById('avatarInput');
    const avatarPreview = document.getElementById('avatarPreview');

    // Generate Interest tags as a clickable cloud
    INTERESTS.forEach(interest => {
        const tag = document.createElement('div');
        tag.className = 'interest-tag-clickable';
        tag.textContent = interest;
        tag.dataset.value = interest;
        tag.addEventListener('click', () => {
            tag.classList.toggle('active');
        });
        interestsContainer.appendChild(tag);
    });

    // Handle avatar preview and store the file
    avatarInput.addEventListener('change', () => {
        const file = avatarInput.files[0];
        if (file) {
            avatarFileToUpload = file;
            const reader = new FileReader();
            reader.onload = (e) => {
                avatarPreview.src = e.target.result;
            };
            reader.readAsDataURL(file);
        }
    });

    // Load existing profile
    try {
        const user = await API.authenticatedFetch('/profile/me', { suppressErrorToast: true });
        if (user) {
            document.getElementById('nickname').value = user.nickname || '';
            document.getElementById('gender').value = user.gender || 'MALE';
            if (user.dateOfBirth) {
                document.getElementById('dateOfBirth').value = user.dateOfBirth.split('T')[0];
            }
            document.getElementById('city').value = user.city || '';
            document.getElementById('bio').value = user.bio || '';
            if (user.avatar) {
                avatarPreview.src = user.avatar;
            }
            if (user.interests) {
                document.querySelectorAll('.interest-tag-clickable').forEach(tag => {
                    if (user.interests.includes(tag.dataset.value)) {
                        tag.classList.add('active');
                    }
                });
            }
        }
    } catch (e) {
        console.warn('Could not load profile:', e);
    }

    // Handle Submit
    document.getElementById('profileForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const form = e.target;
        const submitBtn = form.querySelector('button');
        
        const nicknameValue = form.nickname.value.trim();
        if (!nicknameValue) {
            showToast('Please provide a nickname.', 'error');
            return;
        }
        
        submitBtn.disabled = true;
        submitBtn.textContent = 'Saving...';

        // 1. Upload photo FIRST if it has been selected
        if (avatarFileToUpload) {
            try {
                await API.uploadPhoto(avatarFileToUpload);
            } catch (error) {
                showToast('Avatar upload failed: ' + error.message, 'error');
                submitBtn.disabled = false;
                submitBtn.textContent = 'Complete Profile';
                return;
            }
        }
        
        // 2. Then, submit all profile data
        const selectedInterests = Array.from(document.querySelectorAll('.interest-tag-clickable.active')).map(tag => tag.dataset.value);
        const dobValue = form.dateOfBirth.value;
        const payload = {
            nickname: nicknameValue,
            gender: form.gender.value,
            dateOfBirth: dobValue ? dobValue : null,
            city: form.city.value,
            bio: form.bio.value,
            interests: selectedInterests
        };

        try {
            // This PUT request will either create a new profile or update an existing one
            const updatedProfile = await API.authenticatedFetch('/profile/me', {
                method: 'PUT',
                body: JSON.stringify(payload)
            });
            
            const currentUserStr = localStorage.getItem('user');
            if (currentUserStr) {
                let currentUser = JSON.parse(currentUserStr);
                currentUser = { ...currentUser, ...updatedProfile };
                localStorage.setItem('user', JSON.stringify(currentUser));
            }

            showToast('Profile saved successfully!', 'success');
            window.location.href = 'chat.html';
        } catch (error) {
            showToast('Failed to save profile: ' + error.message, 'error');
        } finally {
            submitBtn.disabled = false;
            submitBtn.textContent = 'Complete Profile';
        }
    });
});