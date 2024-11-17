import { apiRequest } from '@/router/index';

export const hasPermission = async (userPayload, boardDetail, allowRoutes, routeName) => {
    if (!boardDetail) {
        console.error('Board detail is missing');
        return { isOwner: false, allowed: false };
    }

    if (userPayload?.oid === boardDetail.owner.userId) {
        return { isOwner: true, allowed: true }; // เจ้าของสามารถเข้าถึงได้ทั้งหมด
    }

    try {
        const responseCollaborators = await apiRequest(`${import.meta.env.VITE_BASE_URL}/v3/boards/${boardDetail.id}/collabs`);
        const data = await responseCollaborators.json();
        const collaborators = data.collaborators;  // เข้าถึง array จากฟิลด์ collaborators

        console.log(collaborators);

        if (Array.isArray(collaborators)) {
            const collaborator = collaborators.find(collab => collab.oid === userPayload.oid);

            if (collaborator) {
                if (collaborator.accessRight === 'WRITE' || collaborator.accessRight === 'READ') {
                    return { isOwner: false, allowed: true }; // Collaborator สามารถเข้าถึงได้
                }
            }
        } else {
            console.error('Collaborators is not an array', collaborators);
        }
    } catch (error) {
        console.error('Error fetching board details:', error);
    }

    return { isOwner: false, allowed: false };
};
